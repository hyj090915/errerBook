package com.errerbook.errerbookbackend.domain;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.UUID;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import com.errerbook.errerbookbackend.domain.book.entity.Book;
import com.errerbook.errerbookbackend.domain.card.entity.Card;
import com.errerbook.errerbookbackend.domain.card.entity.CardEnv;
import com.errerbook.errerbookbackend.domain.card.entity.CardImage;
import com.errerbook.errerbookbackend.domain.card.entity.CardLink;
import com.errerbook.errerbookbackend.domain.card.entity.CardStep;
import com.errerbook.errerbookbackend.domain.card.entity.CardView;
import com.errerbook.errerbookbackend.domain.card.entity.EnvironmentKind;
import com.errerbook.errerbookbackend.domain.card.entity.HttpMethod;
import com.errerbook.errerbookbackend.domain.card.entity.RawType;
import com.errerbook.errerbookbackend.domain.category.entity.Category;
import com.errerbook.errerbookbackend.domain.comment.entity.Comment;
import com.errerbook.errerbookbackend.domain.errorentry.entity.Difficulty;
import com.errerbook.errerbookbackend.domain.errorentry.entity.ErrorEntry;
import com.errerbook.errerbookbackend.domain.user.entity.User;
import com.errerbook.errerbookbackend.domain.vote.entity.Vote;
import com.errerbook.errerbookbackend.domain.vote.entity.VoteType;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
class EntityMappingTests {

	@Autowired
	private EntityManager entities;

	@Autowired
	private JdbcTemplate jdbc;

	private User author;
	private Book book;
	private Category category;
	private ErrorEntry error;
	private Card card;

	@BeforeEach
	void createCard() {
		author = persist(new User("author@example.org", "hashed-password", "author"));
		book = persist(new Book("TST", "Test book", null));
		category = persist(new Category("TEST", "Test", "#C9423F", "#FBECEB", 1000));
		error = newError(1);
		card = persist(new Card(error, author, "My solution", "IllegalStateException"));
	}

	@Test
	void loadsErrorCardAndCardDetailsAfterClearingTheSession() {
		error.setFixedValue("IllegalStateException");
		error.setAiConfidence(new BigDecimal("0.83"));
		card.setStackTrace("java.lang.IllegalStateException\n at example.Main.run(Main.java:15)");
		card.setHttpMethod(HttpMethod.GET);
		card.setHttpStatus((short) 500);

		Card symptom = persist(new Card(error, author, "Symptom report", RawType.SYMPTOM, "The screen is blank"));
		CardEnv env = persist(new CardEnv(card, EnvironmentKind.LANGUAGE, "Java", null, 1));
		CardStep step = persist(new CardStep(card, 1, "Open the page"));
		CardLink link = persist(new CardLink(card, 1, "https://example.org/details"));
		CardImage image = persist(new CardImage(card, 1, "screenshots/crash.png"));
		flushAndClear();

		Card stored = entities.find(Card.class, card.getId());
		assertThat(stored.getId()).isPositive().isNotEqualTo(symptom.getId());
		assertThat(stored.getRawType()).isEqualTo(RawType.RAW);
		assertThat(stored.getStackTrace()).isEqualTo(card.getStackTrace());
		assertThat(stored.getHttpMethod()).isEqualTo(HttpMethod.GET);
		assertThat(stored.getHttpStatus()).isEqualTo((short) 500);
		assertThat(stored.getUser().getEmail()).isEqualTo(author.getEmail());
		assertThat(entities.find(Card.class, symptom.getId()).getRawType()).isEqualTo(RawType.SYMPTOM);

		ErrorEntry storedError = stored.getErrorEntry();
		assertThat(storedError.getBook().getCode()).isEqualTo("TST");
		assertThat(storedError.getCategory().getCode()).isEqualTo("TEST");
		assertThat(storedError.getFirstFinder().getId()).isEqualTo(author.getId());
		assertThat(storedError.getAiConfidence()).isEqualByComparingTo("0.83");
		assertThat(storedError.getFixedValue()).isEqualTo("IllegalStateException");

		CardEnv storedEnv = entities.find(CardEnv.class, env.getId());
		assertThat(storedEnv.getCard().getId()).isEqualTo(card.getId());
		assertThat(storedEnv.getKind()).isEqualTo(EnvironmentKind.LANGUAGE);
		assertThat(storedEnv.getVersion()).isNull();
		assertThat(entities.find(CardStep.class, step.getId()).getContent()).isEqualTo("Open the page");
		assertThat(entities.find(CardLink.class, link.getId()).getUrl()).isEqualTo("https://example.org/details");
		assertThat(entities.find(CardImage.class, image.getId()).getS3Key()).isEqualTo("screenshots/crash.png");
	}

	@Test
	void representativeMustBelongToTheSameErrorAndCanBeCleared() {
		ErrorEntry otherError = newError(2);
		error.assignRepresentativeCard(card);
		flushAndClear();

		ErrorEntry stored = entities.find(ErrorEntry.class, error.getId());
		assertThat(stored.getRepresentativeCard().getId()).isEqualTo(card.getId());
		assertThat(stored.getRepresentativeScore()).isEqualTo(card.getScore());
		assertThat(entities.find(ErrorEntry.class, otherError.getId()).getRepresentativeCard()).isNull();
		assertThatThrownBy(() -> jdbc.update("UPDATE error_entries SET representative_card_id = ? WHERE id = ?",
				card.getId(), otherError.getId())).isInstanceOf(DataIntegrityViolationException.class);

		stored.assignRepresentativeCard(null);
		flushAndClear();
		ErrorEntry cleared = entities.find(ErrorEntry.class, error.getId());
		assertThat(cleared.getRepresentativeCard()).isNull();
		assertThat(cleared.getRepresentativeScore()).isNull();
	}

	@Test
	void removingACommentOrCardHidesItAndRetainsItsRow() {
		Comment comment = persist(new Comment(card, author, "I reproduced this"));
		flushAndClear();

		Comment stored = entities.find(Comment.class, comment.getId());
		assertThat(stored.getContent()).isEqualTo("I reproduced this");
		assertThat(stored.getCard().getId()).isEqualTo(card.getId());
		entities.remove(stored);
		entities.remove(entities.find(Card.class, card.getId()));
		flushAndClear();

		assertThat(entities.find(Comment.class, comment.getId())).isNull();
		assertThat(entities.find(Card.class, card.getId())).isNull();
		assertThat(jdbc.queryForObject("SELECT deleted_at IS NOT NULL FROM comments WHERE id = ?",
				Boolean.class, comment.getId())).isTrue();
		assertThat(jdbc.queryForObject("SELECT deleted_at IS NOT NULL FROM cards WHERE id = ?",
				Boolean.class, card.getId())).isTrue();
		assertThat(entities.find(ErrorEntry.class, error.getId())).isNotNull();
	}

	@Test
	void editingCardTextPreservesIndependentlyUpdatedCounts() {
		jdbc.update("UPDATE cards SET view_count = 10, score = 2.4 WHERE id = ?", card.getId());
		card.setTitle("Updated solution");
		flushAndClear();

		Card stored = entities.find(Card.class, card.getId());
		assertThat(stored.getTitle()).isEqualTo("Updated solution");
		assertThat(stored.getViewCount()).isEqualTo(10);
		assertThat(stored.getScore()).isEqualTo(2.4);
	}

	@Test
	void editingPreviouslyLoadedContentCannotRestoreDeletedRows() {
		Comment comment = persist(new Comment(card, author, "Before edit"));
		jdbc.update("UPDATE cards SET deleted_at = CURRENT_TIMESTAMP WHERE id = ?", card.getId());
		jdbc.update("UPDATE comments SET deleted_at = CURRENT_TIMESTAMP WHERE id = ?", comment.getId());

		card.setTitle("After edit");
		comment.setContent("After edit");
		flushAndClear();

		assertThat(entities.find(Card.class, card.getId())).isNull();
		assertThat(entities.find(Comment.class, comment.getId())).isNull();
	}

	@Test
	void limitsViewsToOnePerCardActorAndDay() {
		LocalDate day = LocalDate.of(2026, 12, 7);
		UUID guestKey = UUID.randomUUID();
		User visitor = persist(new User("visitor@example.org", "hashed-password", "visitor"));
		CardView memberView = persist(CardView.forUser(card, author, day));
		CardView guestView = persist(CardView.forGuest(card, guestKey, day));
		persist(CardView.forUser(card, visitor, day));
		persist(CardView.forGuest(card, UUID.randomUUID(), day));
		persist(CardView.forUser(card, author, day.plusDays(1)));
		persist(CardView.forGuest(card, guestKey, day.plusDays(1)));
		flushAndClear();

		CardView member = entities.find(CardView.class, memberView.getId());
		assertThat(member.getUser().getId()).isEqualTo(author.getId());
		assertThat(member.getGuestKey()).isNull();
		CardView guest = entities.find(CardView.class, guestView.getId());
		assertThat(guest.getGuestKey()).isEqualTo(guestKey);
		assertThat(guest.getUser()).isNull();
		assertThat(guest.getCard().getId()).isEqualTo(card.getId());
		assertThat(guest.getViewDate()).isEqualTo(day);

		assertThatThrownBy(() -> insertView(author.getId(), null, day)).isInstanceOf(DuplicateKeyException.class);
		assertThatThrownBy(() -> insertView(null, guestKey, day)).isInstanceOf(DuplicateKeyException.class);
		LocalDate unusedDay = day.plusDays(2);
		assertViewActorCheckFails(null, null, unusedDay);
		assertViewActorCheckFails(author.getId(), guestKey, unusedDay);
	}

	@Test
	void eachUserGetsOneVotePerCard() {
		User voter = persist(new User("voter@example.org", "hashed-password", "voter"));
		Vote vote = persist(new Vote(card, voter, VoteType.LIKE));
		flushAndClear();

		Vote stored = entities.find(Vote.class, vote.getId());
		assertThat(stored.getCard().getId()).isEqualTo(card.getId());
		assertThat(stored.getUser().getId()).isEqualTo(voter.getId());
		assertThat(stored.getType()).isEqualTo(VoteType.LIKE);
		assertThatThrownBy(() -> jdbc.update("""
				INSERT INTO votes (card_id, user_id, type, created_at, updated_at)
				VALUES (?, ?, 'DISLIKE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
				""", card.getId(), voter.getId())).isInstanceOf(DuplicateKeyException.class);
	}

	private ErrorEntry newError(int number) {
		return persist(new ErrorEntry(book, number, "Failure", category, Difficulty.EASY,
				"IllegalStateException", RawType.RAW, author));
	}

	private <T> T persist(T entity) {
		entities.persist(entity);
		return entity;
	}

	private void flushAndClear() {
		entities.flush();
		entities.clear();
	}

	private void assertViewActorCheckFails(Long userId, UUID guestKey, LocalDate day) {
		assertThatThrownBy(() -> insertView(userId, guestKey, day))
				.isInstanceOf(DataAccessException.class)
				.rootCause().isInstanceOfSatisfying(SQLException.class,
						ex -> assertThat(ex.getErrorCode()).as("MySQL check constraint violation").isEqualTo(3819));
	}

	private void insertView(Long userId, UUID guestKey, LocalDate day) {
		jdbc.update("INSERT INTO card_views (card_id, user_id, guest_key, view_date) VALUES (?, ?, ?, ?)",
				card.getId(), userId, guestKey == null ? null : guestKey.toString(), day);
	}
}
