package com.errerbook.errerbookbackend.domain.errorentry;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import static org.assertj.core.api.Assertions.assertThat;

// 비슷한 오류는 FULLTEXT라 커밋된 행만 보므로 데이터를 직접 넣고 지운다.
@SpringBootTest
@AutoConfigureMockMvc
class ErrorDetailApiTests {

	@Autowired
	private MockMvcTester mvc;

	@Autowired
	private JdbcTemplate jdbc;

	private int bookId;
	private int userId;
	private int target;
	private int sameCategory;
	private int otherCategory;
	private int unrelated;
	private int deletedEntry;
	private int topCard;
	private int foldedCard;

	@BeforeEach
	void createErrors() {
		jdbc.update("INSERT INTO users (email, password, nickname, created_at) VALUES ('error-detail@example.org', 'x', 'error-detail', NOW())");
		userId = id("SELECT id FROM users WHERE nickname = 'error-detail'");
		jdbc.update("INSERT INTO books (code, name, created_at) VALUES ('TED', '테스트 오류 상세', NOW())");
		bookId = id("SELECT id FROM books WHERE code = 'TED'");

		target = entry(1, "지연 로딩 프록시 초기화 실패", "RUNTIME", "LazyInitializationException");
		sameCategory = entry(2, "지연 로딩 컬렉션 초기화 실패", "RUNTIME", "LazyInitializationException");
		otherCategory = entry(3, "프록시 서버 설정 누락", "CONFIG", null);
		unrelated = entry(4, "포트 충돌", "CONFIG", "8080");
		deletedEntry = entry(5, "지연 로딩 복사본", "RUNTIME", "LazyInitializationException");
		jdbc.update("UPDATE error_entries SET deleted_at = NOW() WHERE id = ?", deletedEntry);

		topCard = card(target, "fetch join으로 해결", 12, 0, 30.0);
		foldedCard = card(target, "모든 출처 허용", 2, 16, -20.0);
		int middle = card(target, "readOnly 트랜잭션", 5, 1, 10.0);
		int deletedCard = card(target, "삭제된 카드", 0, 0, 99.0);
		jdbc.update("UPDATE cards SET deleted_at = NOW() WHERE id = ?", deletedCard);
		jdbc.update("UPDATE error_entries SET representative_card_id = ?, representative_score = 30 WHERE id = ?",
			topCard, target);
		assertThat(middle).isPositive();
		// InnoDB FULLTEXT는 새 행을 바로 반영하지 않을 수 있어서, 인덱스를 동기화한 뒤 검색한다
		jdbc.execute("OPTIMIZE TABLE error_entries, cards");
	}

	@AfterEach
	void cleanUp() {
		jdbc.update("UPDATE error_entries SET representative_card_id = NULL WHERE book_id = ?", bookId);
		jdbc.update("DELETE c FROM cards c JOIN error_entries e ON e.id = c.error_entry_id WHERE e.book_id = ?", bookId);
		jdbc.update("DELETE FROM error_entries WHERE book_id = ?", bookId);
		jdbc.update("DELETE FROM books WHERE id = ?", bookId);
		jdbc.update("DELETE FROM users WHERE id = ?", userId);
	}

	@Test
	void returnsErrorBookAndCardDeck() {
		var body = assertThat(mvc.get().uri("/api/errors/{id}", target)).hasStatusOk().bodyJson();
		body.extractingPath("$.error.code").isEqualTo("TED-001");
		body.extractingPath("$.error.category.code").isEqualTo("RUNTIME");
		body.extractingPath("$.error.firstFinder.nickname").isEqualTo("error-detail");
		body.extractingPath("$.error.cardCount").isEqualTo(3);
		body.extractingPath("$.error.createdAt").isNotNull();
		body.extractingPath("$.error.rep.likeCount").isEqualTo(12);
		body.extractingPath("$.error.rep.causeSummary").isEqualTo("fetch join으로 해결");
		body.extractingPath("$.book.code").isEqualTo("TED");
		body.extractingPath("$.representativeCardId").isEqualTo(topCard);
		body.extractingPath("$.cards[*].title").asArray()
			.containsExactly("fetch join으로 해결", "readOnly 트랜잭션", "모든 출처 허용");
		body.extractingPath("$.cards[0].causeSummary").isEqualTo("fetch join으로 해결");
		body.extractingPath("$.cards[2].cardId").isEqualTo(foldedCard);
		body.extractingPath("$.cards[2].folded").isEqualTo(true);
		body.extractingPath("$.cards[0].folded").isEqualTo(false);
	}

	@Test
	void similarErrorsComeFromSameBookExcludingSelfAndDeleted() {
		var body = assertThat(mvc.get().uri("/api/errors/{id}", target)).hasStatusOk().bodyJson();
		body.extractingPath("$.similarErrors[0].errorId").isEqualTo(sameCategory);
		body.extractingPath("$.similarErrors[0].code").isEqualTo("TED-002");
		body.extractingPath("$.similarErrors[*].errorId").asArray()
			.contains(otherCategory)
			.doesNotContain(target, deletedEntry, unrelated);
	}

	@Test
	void errorWithoutCardsHasNullRepresentative() {
		var body = assertThat(mvc.get().uri("/api/errors/{id}", unrelated)).hasStatusOk().bodyJson();
		body.extractingPath("$.representativeCardId").isNull();
		body.extractingPath("$.error.rep").isNull();
		body.extractingPath("$.cards").asArray().isEmpty();
		body.extractingPath("$.error.cardCount").isEqualTo(0);
	}

	@Test
	void missingOrDeletedErrorIsNotFound() {
		assertThat(mvc.get().uri("/api/errors/{id}", Integer.MAX_VALUE))
			.hasStatus(HttpStatus.NOT_FOUND).bodyJson().extractingPath("$.code").isEqualTo("ERROR_NOT_FOUND");
		assertThat(mvc.get().uri("/api/errors/{id}", deletedEntry))
			.hasStatus(HttpStatus.NOT_FOUND).bodyJson().extractingPath("$.code").isEqualTo("ERROR_NOT_FOUND");
	}

	private int entry(int number, String name, String category, String fixedValue) {
		jdbc.update("""
			INSERT INTO error_entries (book_id, number, name, category_id, fixed_value, difficulty, snapshot,
			    snapshot_type, ai_edited, first_finder_id, created_at)
			VALUES (?, ?, ?, (SELECT id FROM categories WHERE code = ?), ?, 'EASY', ?, 'RAW', FALSE, ?, NOW())
			""", bookId, number, name, category, fixedValue, name, userId);
		return id("SELECT id FROM error_entries WHERE book_id = " + bookId + " AND number = " + number);
	}

	private int card(int entryId, String title, int likes, int dislikes, double score) {
		jdbc.update("""
			INSERT INTO cards (error_entry_id, user_id, title, raw_text, cause, like_count, dislike_count, score,
			    created_at, updated_at)
			VALUES (?, ?, ?, 'raw', ?, ?, ?, ?, NOW(), NOW())
			""", entryId, userId, title, title, likes, dislikes, score);
		return id("SELECT MAX(id) FROM cards WHERE error_entry_id = " + entryId);
	}

	private int id(String sql) {
		return jdbc.queryForObject(sql, Integer.class);
	}
}
