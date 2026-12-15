package com.errerbook.errerbookbackend.domain.card;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.transaction.annotation.Transactional;

import com.errerbook.errerbookbackend.global.security.JwtTokenProvider;
import com.errerbook.errerbookbackend.support.TestFixtures;

import static org.assertj.core.api.Assertions.assertThat;

// 토큰이 있으면 카드 상세의 조회수, myVote, isMine과 댓글 목록의 isMine을 로그인 사용자 기준으로 채운다.
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class LoggedInViewerApiTests {

	@Autowired
	private MockMvcTester mvc;

	@Autowired
	private JdbcTemplate jdbc;

	@Autowired
	private JwtTokenProvider tokens;

	private long author;
	private long reader;
	private long cardId;

	@BeforeEach
	void setUp() {
		TestFixtures fixtures = new TestFixtures(jdbc);
		author = fixtures.user("viewer-author");
		reader = fixtures.user("viewer-reader");
		long entry = fixtures.errorEntry(fixtures.book("TLV"), 1, author);
		cardId = fixtures.card(entry, author, "로그인 조회 카드");
		jdbc.update("INSERT INTO votes (card_id, user_id, type, created_at, updated_at) VALUES (?, ?, 'LIKE', NOW(), NOW())",
			cardId, reader);
		fixtures.comment(cardId, author, "작성자 댓글");
		fixtures.comment(cardId, reader, "읽는 사람 댓글");
	}

	@Test
	void cardShowsMyVoteAndCountsViewOncePerUser() {
		var body = assertThat(mvc.get().uri("/api/cards/{id}", cardId).header(HttpHeaders.AUTHORIZATION, bearer(reader)))
			.hasStatusOk().bodyJson();
		body.extractingPath("$.myVote").isEqualTo("LIKE");
		body.extractingPath("$.isMine").isEqualTo(false);
		body.extractingPath("$.viewCount").isEqualTo(1);

		assertThat(mvc.get().uri("/api/cards/{id}", cardId).header(HttpHeaders.AUTHORIZATION, bearer(reader)))
			.hasStatusOk().bodyJson().extractingPath("$.viewCount").isEqualTo(1);
		assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM card_views WHERE card_id = ? AND user_id = ?",
			Integer.class, cardId, reader)).isEqualTo(1);
	}

	@Test
	void loggedInUserGetsNoGuestCookie() {
		assertThat(mvc.get().uri("/api/cards/{id}", cardId).header(HttpHeaders.AUTHORIZATION, bearer(reader)))
			.hasStatusOk().cookies().doesNotContainCookie("guest_key");
	}

	@Test
	void authorSeesOwnCard() {
		var body = assertThat(mvc.get().uri("/api/cards/{id}", cardId).header(HttpHeaders.AUTHORIZATION, bearer(author)))
			.hasStatusOk().bodyJson();
		body.extractingPath("$.isMine").isEqualTo(true);
		body.extractingPath("$.myVote").isNull();
	}

	@Test
	void commentsMarkOnlyMine() {
		var body = assertThat(mvc.get().uri("/api/cards/{id}/comments", cardId).header(HttpHeaders.AUTHORIZATION, bearer(reader)))
			.hasStatusOk().bodyJson();
		body.extractingPath("$.content[?(@.isMine == true)].content").asArray().containsExactly("읽는 사람 댓글");

		assertThat(mvc.get().uri("/api/cards/{id}/comments", cardId))
			.hasStatusOk().bodyJson().extractingPath("$.content[?(@.isMine == true)]").asArray().isEmpty();
	}

	private String bearer(long userId) {
		return "Bearer " + tokens.issue(userId);
	}
}
