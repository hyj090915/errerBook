package com.errerbook.errerbookbackend.domain.comment;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class CommentListApiTests {

	@Autowired
	private MockMvcTester mvc;

	@Autowired
	private JdbcTemplate jdbc;

	private int cardId;
	private int emptyCardId;

	@BeforeEach
	void createComments() {
		jdbc.update("INSERT INTO users (email, password, nickname, created_at) VALUES ('comment-list@example.org', 'x', 'comment-list', NOW())");
		int userId = id("SELECT id FROM users WHERE nickname = 'comment-list'");
		jdbc.update("INSERT INTO books (code, name, created_at) VALUES ('TCL', '테스트 댓글 목록', NOW())");
		int bookId = id("SELECT id FROM books WHERE code = 'TCL'");
		jdbc.update("""
			INSERT INTO error_entries (book_id, number, name, category_id, difficulty, snapshot, snapshot_type,
			    ai_edited, first_finder_id, created_at)
			VALUES (?, 1, '댓글 테스트', (SELECT id FROM categories WHERE code = 'RUNTIME'), 'EASY', 's', 'RAW', FALSE, ?, NOW())
			""", bookId, userId);
		int entryId = id("SELECT id FROM error_entries WHERE book_id = " + bookId);
		jdbc.update("INSERT INTO cards (error_entry_id, user_id, title, raw_text, created_at, updated_at) VALUES (?, ?, '댓글 카드', 'raw', NOW(), NOW())", entryId, userId);
		cardId = id("SELECT MAX(id) FROM cards WHERE error_entry_id = " + entryId);
		jdbc.update("INSERT INTO cards (error_entry_id, user_id, title, raw_text, created_at, updated_at) VALUES (?, ?, '빈 카드', 'raw', NOW(), NOW())", entryId, userId);
		emptyCardId = id("SELECT MAX(id) FROM cards WHERE error_entry_id = " + entryId);

		comment(userId, "오래된 댓글", 3, false);
		comment(userId, "중간 댓글", 2, false);
		comment(userId, "삭제된 댓글", 1, true);
		comment(userId, "최근 댓글", 0, false);
	}

	@Test
	void listsNewestFirstWithoutDeleted() {
		var body = assertThat(mvc.get().uri("/api/cards/{id}/comments", cardId)).hasStatusOk().bodyJson();
		body.extractingPath("$.content[*].content").asArray().containsExactly("최근 댓글", "중간 댓글", "오래된 댓글");
		body.extractingPath("$.content[0].author.nickname").isEqualTo("comment-list");
		body.extractingPath("$.content[0].isMine").isEqualTo(false);
		body.extractingPath("$.page.totalElements").isEqualTo(3);
	}

	@Test
	void pagesComments() {
		var body = assertThat(mvc.get().uri("/api/cards/{id}/comments?page=1&size=2", cardId)).hasStatusOk().bodyJson();
		body.extractingPath("$.content[*].content").asArray().containsExactly("오래된 댓글");
		body.extractingPath("$.page.totalPages").isEqualTo(2);
	}

	@Test
	void cardWithoutCommentsReturnsEmptyPage() {
		assertThat(mvc.get().uri("/api/cards/{id}/comments", emptyCardId)).hasStatusOk().bodyJson()
			.extractingPath("$.content").asArray().isEmpty();
	}

	@Test
	void missingOrDeletedCardIsNotFound() {
		jdbc.update("UPDATE cards SET deleted_at = NOW() WHERE id = ?", emptyCardId);
		assertThat(mvc.get().uri("/api/cards/{id}/comments", emptyCardId))
			.hasStatus(HttpStatus.NOT_FOUND).bodyJson().extractingPath("$.code").isEqualTo("CARD_NOT_FOUND");
		assertThat(mvc.get().uri("/api/cards/{id}/comments", Integer.MAX_VALUE))
			.hasStatus(HttpStatus.NOT_FOUND).bodyJson().extractingPath("$.code").isEqualTo("CARD_NOT_FOUND");
	}

	private void comment(int userId, String content, int daysAgo, boolean deleted) {
		jdbc.update("""
			INSERT INTO comments (card_id, user_id, content, created_at, updated_at, deleted_at)
			VALUES (?, ?, ?, NOW() - INTERVAL ? DAY, NOW() - INTERVAL ? DAY, IF(?, NOW(), NULL))
			""", cardId, userId, content, daysAgo, daysAgo, deleted);
	}

	private int id(String sql) {
		return jdbc.queryForObject(sql, Integer.class);
	}
}
