package com.errerbook.errerbookbackend.domain.vote;

import jakarta.persistence.EntityManager;

import org.assertj.core.data.Offset;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.assertj.MvcTestResult;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.transaction.annotation.Transactional;

import com.errerbook.errerbookbackend.global.security.JwtTokenProvider;
import com.errerbook.errerbookbackend.support.TestFixtures;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class VoteApiTests {

	@Autowired
	private MockMvcTester mvc;

	@Autowired
	private JdbcTemplate jdbc;

	@Autowired
	private JwtTokenProvider tokens;

	@Autowired
	private EntityManager entities;

	private long author;
	private long voter;
	private long entry;
	private long cardA;
	private long cardB;

	@BeforeEach
	void setUp() {
		TestFixtures fixtures = new TestFixtures(jdbc);
		author = fixtures.user("vote-author");
		voter = fixtures.user("vote-voter");
		entry = fixtures.errorEntry(fixtures.book("TVT"), 1, author);
		cardA = fixtures.card(entry, author, "카드 A");
		cardB = fixtures.card(entry, author, "카드 B");
		jdbc.update("UPDATE error_entries SET representative_card_id = ?, representative_score = 0 WHERE id = ?", cardA, entry);
	}

	@Test
	void likeRaisesScoreAndRepresentative() {
		var body = assertThat(vote(cardB, voter, "LIKE")).hasStatusOk().bodyJson();
		body.extractingPath("$.likeCount").isEqualTo(1);
		body.extractingPath("$.dislikeCount").isEqualTo(0);
		body.extractingPath("$.myVote").isEqualTo("LIKE");

		assertThat(score(cardB)).isCloseTo(2.0, Offset.offset(0.0001));
		// 테스트 트랜잭션은 커밋하지 않으므로 대표 카드 변경을 DB에 반영한 뒤 확인
		entities.flush();
		assertThat(jdbc.queryForObject("SELECT representative_card_id FROM error_entries WHERE id = ?", Long.class, entry))
			.isEqualTo(cardB);
		assertThat(jdbc.queryForObject("SELECT representative_score FROM error_entries WHERE id = ?", Double.class, entry))
			.isCloseTo(2.0, Offset.offset(0.0001));
	}

	@Test
	void changingVoteMovesCount() {
		vote(cardB, voter, "LIKE");
		var body = assertThat(vote(cardB, voter, "DISLIKE")).hasStatusOk().bodyJson();
		body.extractingPath("$.likeCount").isEqualTo(0);
		body.extractingPath("$.dislikeCount").isEqualTo(1);
		body.extractingPath("$.myVote").isEqualTo("DISLIKE");

		assertThat(score(cardB)).isCloseTo(-2.0, Offset.offset(0.0001));
		assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM votes WHERE card_id = ?", Integer.class, cardB)).isEqualTo(1);
	}

	@Test
	void sameVoteTwiceCountsOnce() {
		vote(cardB, voter, "LIKE");
		assertThat(vote(cardB, voter, "LIKE")).hasStatusOk().bodyJson().extractingPath("$.likeCount").isEqualTo(1);
	}

	@Test
	void cancelRemovesVoteAndIsSafeToRepeat() {
		vote(cardB, voter, "LIKE");

		var body = assertThat(cancel(cardB, voter)).hasStatusOk().bodyJson();
		body.extractingPath("$.likeCount").isEqualTo(0);
		body.extractingPath("$.myVote").isNull();
		assertThat(score(cardB)).isCloseTo(0.0, Offset.offset(0.0001));

		assertThat(cancel(cardB, voter)).hasStatusOk().bodyJson().extractingPath("$.likeCount").isEqualTo(0);
	}

	@Test
	void ownCardCannotBeVoted() {
		MvcTestResult result = vote(cardA, author, "LIKE");

		assertThat(result).hasStatus(HttpStatus.BAD_REQUEST);
		assertThat(result).bodyJson().extractingPath("$.code").isEqualTo("SELF_VOTE");
	}

	@Test
	void invalidRequestsAreRejected() {
		assertThat(vote(cardB, voter, null)).hasStatus(HttpStatus.BAD_REQUEST);
		assertThat(vote(cardB, voter, "LOVE")).hasStatus(HttpStatus.BAD_REQUEST);

		jdbc.update("UPDATE cards SET deleted_at = NOW() WHERE id = ?", cardB);
		MvcTestResult deleted = vote(cardB, voter, "LIKE");
		assertThat(deleted).hasStatus(HttpStatus.NOT_FOUND);
		assertThat(deleted).bodyJson().extractingPath("$.code").isEqualTo("CARD_NOT_FOUND");
	}

	private MvcTestResult vote(long cardId, long userId, String type) {
		String body = type == null ? "{}" : "{\"type\":\"" + type + "\"}";
		return mvc.put().uri("/api/cards/{id}/vote", cardId)
			.header(HttpHeaders.AUTHORIZATION, "Bearer " + tokens.issue(userId))
			.contentType(MediaType.APPLICATION_JSON)
			.content(body)
			.exchange();
	}

	private MvcTestResult cancel(long cardId, long userId) {
		return mvc.delete().uri("/api/cards/{id}/vote", cardId)
			.header(HttpHeaders.AUTHORIZATION, "Bearer " + tokens.issue(userId))
			.exchange();
	}

	private double score(long cardId) {
		return jdbc.queryForObject("SELECT score FROM cards WHERE id = ?", Double.class, cardId);
	}
}
