package com.errerbook.errerbookbackend.domain.comment;

import jakarta.persistence.EntityManager;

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
class CommentWriteApiTests {

	@Autowired
	private MockMvcTester mvc;

	@Autowired
	private JdbcTemplate jdbc;

	@Autowired
	private JwtTokenProvider tokens;

	@Autowired
	private EntityManager entities;

	private long writer;
	private long other;
	private long cardId;

	@BeforeEach
	void setUp() {
		TestFixtures fixtures = new TestFixtures(jdbc);
		writer = fixtures.user("comment-writer");
		other = fixtures.user("comment-other");
		cardId = fixtures.card(fixtures.errorEntry(fixtures.book("TCW"), 1, writer), writer, "댓글 카드");
	}

	@Test
	void createReturnsCommentAndShowsInList() {
		MvcTestResult result = create(cardId, writer, "  좋은 정리 감사합니다  ");

		assertThat(result).hasStatus(HttpStatus.CREATED);
		var body = assertThat(result).bodyJson();
		body.extractingPath("$.content").isEqualTo("좋은 정리 감사합니다");
		body.extractingPath("$.author.nickname").isEqualTo("comment-writer");
		body.extractingPath("$.isMine").isEqualTo(true);

		assertThat(mvc.get().uri("/api/cards/{id}/comments", cardId))
			.hasStatusOk().bodyJson().extractingPath("$.content[0].content").isEqualTo("좋은 정리 감사합니다");
	}

	@Test
	void createValidatesInputAndCard() {
		assertError(create(cardId, writer, "   "), HttpStatus.BAD_REQUEST, "INVALID_INPUT");
		assertError(create(cardId, writer, "가".repeat(1001)), HttpStatus.BAD_REQUEST, "INVALID_INPUT");
		assertError(create(999_999L, writer, "없는 카드"), HttpStatus.NOT_FOUND, "CARD_NOT_FOUND");
	}

	@Test
	void onlyAuthorCanUpdate() {
		long commentId = commentIdOf(create(cardId, writer, "처음 내용"));

		assertError(update(commentId, other, "남이 고침"), HttpStatus.FORBIDDEN, "NOT_AUTHOR");

		MvcTestResult result = update(commentId, writer, "고친 내용");
		assertThat(result).hasStatusOk();
		assertThat(result).bodyJson().extractingPath("$.content").isEqualTo("고친 내용");
		assertThat(jdbc.queryForObject("SELECT content FROM comments WHERE id = ?", String.class, commentId))
			.isEqualTo("고친 내용");
	}

	@Test
	void onlyAuthorCanDeleteAndItIsSoft() {
		long commentId = commentIdOf(create(cardId, writer, "지울 댓글"));

		assertError(delete(commentId, other), HttpStatus.FORBIDDEN, "NOT_AUTHOR");

		assertThat(delete(commentId, writer)).hasStatus(HttpStatus.NO_CONTENT);
		// 테스트 트랜잭션은 커밋하지 않으므로 삭제를 DB에 반영한 뒤 확인
		entities.flush();
		assertThat(jdbc.queryForObject("SELECT deleted_at IS NOT NULL FROM comments WHERE id = ?", Boolean.class, commentId))
			.isTrue();
		assertThat(mvc.get().uri("/api/cards/{id}/comments", cardId))
			.hasStatusOk().bodyJson().extractingPath("$.content").asArray().isEmpty();

		assertError(delete(commentId, writer), HttpStatus.NOT_FOUND, "COMMENT_NOT_FOUND");
		assertError(update(commentId, writer, "지운 뒤 수정"), HttpStatus.NOT_FOUND, "COMMENT_NOT_FOUND");
	}

	private MvcTestResult create(long card, long userId, String content) {
		return mvc.post().uri("/api/cards/{id}/comments", card)
			.header(HttpHeaders.AUTHORIZATION, bearer(userId))
			.contentType(MediaType.APPLICATION_JSON)
			.content(json(content))
			.exchange();
	}

	private MvcTestResult update(long commentId, long userId, String content) {
		return mvc.patch().uri("/api/comments/{id}", commentId)
			.header(HttpHeaders.AUTHORIZATION, bearer(userId))
			.contentType(MediaType.APPLICATION_JSON)
			.content(json(content))
			.exchange();
	}

	private MvcTestResult delete(long commentId, long userId) {
		return mvc.delete().uri("/api/comments/{id}", commentId)
			.header(HttpHeaders.AUTHORIZATION, bearer(userId))
			.exchange();
	}

	private long commentIdOf(MvcTestResult result) {
		assertThat(result).hasStatus(HttpStatus.CREATED);
		return jdbc.queryForObject("SELECT MAX(id) FROM comments", Long.class);
	}

	private String bearer(long userId) {
		return "Bearer " + tokens.issue(userId);
	}

	private static String json(String content) {
		return "{\"content\":\"" + content + "\"}";
	}

	private static void assertError(MvcTestResult result, HttpStatus status, String code) {
		assertThat(result).hasStatus(status);
		assertThat(result).bodyJson().extractingPath("$.code").isEqualTo(code);
	}
}
