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

// FULLTEXT 검색은 커밋되고 인덱스에 반영된 행만 보기 때문에 트랜잭션 롤백 대신 직접 넣고 지운다.
@SpringBootTest
@AutoConfigureMockMvc
class ErrorListApiTests {

	@Autowired
	private MockMvcTester mvc;

	@Autowired
	private JdbcTemplate jdbc;

	private int bookId;
	private int userId;
	private int lazy;
	private int proxy;
	private int port;
	private int failure;

	@BeforeEach
	void createErrors() {
		jdbc.update("INSERT INTO users (email, password, nickname, created_at) VALUES ('error-list@example.org', 'x', 'error-list', NOW())");
		userId = id("SELECT id FROM users WHERE nickname = 'error-list'");
		jdbc.update("INSERT INTO books (code, name, created_at) VALUES ('TEL', '테스트 오류 목록', NOW())");
		bookId = id("SELECT id FROM books WHERE code = 'TEL'");

		lazy = entry(1, "세션 만료 후 엔티티 접근 실패", "RUNTIME", "MEDIUM", "LazyInitializationException", 3);
		proxy = entry(2, "initialize proxy 세션 종료 후 접근", "RUNTIME", "EASY", null, 2);
		port = entry(3, "포트 충돌", "CONFIG", "BEGINNER", "Port 8080 was already in use", 1);
		int deleted = entry(4, "삭제된 오류", "CONFIG", "EASY", "LazyInitializationException", 1);
		jdbc.update("UPDATE error_entries SET deleted_at = NOW() WHERE id = ?", deleted);

		int lazyTop = card(lazy, "가".repeat(45) + "." + "나".repeat(30), 3, 40, 10.0);
		card(lazy, "짧은 원인", 1, 10, 3.0);
		int lazyDeleted = card(lazy, "삭제된 카드", 0, 0, 0.0);
		jdbc.update("UPDATE cards SET deleted_at = NOW() WHERE id = ?", lazyDeleted);
		int proxyTop = card(proxy, "세션이 닫혔어요.", 5, 80, 20.0);
		jdbc.update("INSERT INTO cards (error_entry_id, user_id, title, raw_text, created_at, updated_at) VALUES (?, ?, '포트 카드', 'HikariPool-1 - Connection is not available, request timed out after 30000ms', NOW(), NOW())", port, userId);
		failure = entry(5, "토큰 검증 실패", "CONFIG", "HARD", "SignatureException", 1);
		representative(lazy, lazyTop, 10.0);
		representative(proxy, proxyTop, 20.0);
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
	void popularByDefaultWithItemFields() {
		var body = assertThat(mvc.get().uri("/api/books/{id}/errors", bookId)).hasStatusOk().bodyJson();
		body.extractingPath("$.content[*].errorId").asArray().containsExactly(proxy, lazy, port, failure);
		body.extractingPath("$.content[1].code").isEqualTo("TEL-001");
		body.extractingPath("$.content[*].cardCount").asArray().containsExactly(1, 2, 1, 0);
		body.extractingPath("$.content[1].category.code").isEqualTo("RUNTIME");
		body.extractingPath("$.content[1].firstFinder.nickname").isEqualTo("error-list");
		body.extractingPath("$.content[1].rep.likeCount").isEqualTo(3);
		body.extractingPath("$.content[1].rep.causeSummary").isEqualTo("가".repeat(45) + ".");
		body.extractingPath("$.content[3].rep").isNull();
		body.extractingPath("$.page.totalElements").isEqualTo(4);
		body.extractingPath("$.recognizedFixedValue").isNull();
	}

	@Test
	void sortsByNumberAndRecent() {
		assertThat(mvc.get().uri("/api/books/{id}/errors?sort=number", bookId)).hasStatusOk().bodyJson()
			.extractingPath("$.content[*].errorId").asArray().containsExactly(lazy, proxy, port, failure);
		assertThat(mvc.get().uri("/api/books/{id}/errors?sort=recent", bookId)).hasStatusOk().bodyJson()
			.extractingPath("$.content[*].errorId").asArray().containsExactly(failure, port, proxy, lazy);
	}

	@Test
	void filtersByCategoryAndDifficulty() {
		assertThat(mvc.get().uri("/api/books/{id}/errors?category=CONFIG", bookId)).hasStatusOk().bodyJson()
			.extractingPath("$.content[*].errorId").asArray().containsExactly(port, failure);
		assertThat(mvc.get().uri("/api/books/{id}/errors?difficulty=easy", bookId)).hasStatusOk().bodyJson()
			.extractingPath("$.content[*].errorId").asArray().containsExactly(proxy);
	}

	@Test
	void searchPutsFixedValueMatchFirstThenFulltext() {
		var body = assertThat(mvc.get().uri("/api/books/{id}/errors", bookId)
			.param("q", "org.hibernate.LazyInitializationException: could not initialize proxy [User#3]")
			.param("sort", "number"))
			.hasStatusOk().bodyJson();
		body.extractingPath("$.recognizedFixedValue").isEqualTo("LazyInitializationException");
		body.extractingPath("$.fixedMatchCount").isEqualTo(1);
		body.extractingPath("$.content[*].errorId").asArray().containsExactly(lazy, proxy);
		body.extractingPath("$.similarCount").isEqualTo(1);
	}

	@Test
	void searchFindsErrorsByCardText() {
		var body = assertThat(mvc.get().uri("/api/books/{id}/errors", bookId).param("q", "HikariPool connection timeout"))
			.hasStatusOk().bodyJson();
		body.extractingPath("$.content[*].errorId").asArray().containsExactly(port);
		body.extractingPath("$.recognizedFixedValue").isNull();
	}

	@Test
	void searchSkipsWeakAccidentalMatches() {
		// "실패"만 겹치는 오류는 1등 점수의 20%에 못 미쳐서 빠진다
		var body = assertThat(mvc.get().uri("/api/books/{id}/errors", bookId).param("q", "세션 만료 후 엔티티 접근 실패"))
			.hasStatusOk().bodyJson();
		body.extractingPath("$.content[*].errorId").asArray().contains(lazy).doesNotContain(failure, port);
	}

	@Test
	void shortQueryFallsBackToNameSearch() {
		var body = assertThat(mvc.get().uri("/api/books/{id}/errors", bookId).param("q", "충"))
			.hasStatusOk().bodyJson();
		body.extractingPath("$.content[*].errorId").asArray().containsExactly(port);
		body.extractingPath("$.similarCount").isEqualTo(1);
	}

	@Test
	void rejectsUnknownBookAndBadDifficulty() {
		assertThat(mvc.get().uri("/api/books/{id}/errors", Integer.MAX_VALUE))
			.hasStatus(HttpStatus.NOT_FOUND).bodyJson().extractingPath("$.code").isEqualTo("BOOK_NOT_FOUND");
		assertThat(mvc.get().uri("/api/books/{id}/errors?difficulty=EXPERT", bookId))
			.hasStatus(HttpStatus.BAD_REQUEST).bodyJson().extractingPath("$.code").isEqualTo("INVALID_INPUT");
	}

	private int entry(int number, String name, String category, String difficulty, String fixedValue, int daysAgo) {
		jdbc.update("""
			INSERT INTO error_entries (book_id, number, name, category_id, fixed_value, difficulty, snapshot,
			    snapshot_type, ai_edited, first_finder_id, created_at)
			VALUES (?, ?, ?, (SELECT id FROM categories WHERE code = ?), ?, ?, ?, 'RAW', FALSE, ?, NOW() - INTERVAL ? DAY)
			""", bookId, number, name, category, fixedValue, difficulty, name, userId, daysAgo);
		return id("SELECT id FROM error_entries WHERE book_id = " + bookId + " AND number = " + number);
	}

	private int card(int entryId, String cause, int likes, int views, double score) {
		jdbc.update("""
			INSERT INTO cards (error_entry_id, user_id, title, raw_text, cause, like_count, view_count, score,
			    created_at, updated_at)
			VALUES (?, ?, ?, 'raw', ?, ?, ?, ?, NOW(), NOW())
			""", entryId, userId, cause, cause, likes, views, score);
		return id("SELECT MAX(id) FROM cards WHERE error_entry_id = " + entryId);
	}

	private void representative(int entryId, int cardId, double score) {
		jdbc.update("UPDATE error_entries SET representative_card_id = ?, representative_score = ? WHERE id = ?",
			cardId, score, entryId);
	}

	private int id(String sql) {
		return jdbc.queryForObject(sql, Integer.class);
	}
}
