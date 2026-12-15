package com.errerbook.errerbookbackend.support;

import org.springframework.jdbc.core.JdbcTemplate;

// API 테스트에서 쓰는 사용자, 책, 오류, 카드를 바로 DB에 넣는다.
public class TestFixtures {

	private final JdbcTemplate jdbc;

	public TestFixtures(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	public long user(String nickname) {
		jdbc.update("INSERT INTO users (email, password, nickname, created_at) VALUES (?, 'x', ?, NOW())",
			nickname + "@example.org", nickname);
		return jdbc.queryForObject("SELECT id FROM users WHERE nickname = ?", Long.class, nickname);
	}

	public long book(String code) {
		jdbc.update("INSERT INTO books (code, name, created_at) VALUES (?, ?, NOW())", code, "테스트 " + code);
		return jdbc.queryForObject("SELECT id FROM books WHERE code = ?", Long.class, code);
	}

	public long errorEntry(long bookId, int number, long finderId) {
		jdbc.update("""
			INSERT INTO error_entries (book_id, number, name, category_id, difficulty, snapshot, snapshot_type,
			    ai_edited, first_finder_id, created_at)
			VALUES (?, ?, '테스트 오류', (SELECT id FROM categories WHERE code = 'RUNTIME'), 'EASY', 's', 'RAW', FALSE, ?, NOW())
			""", bookId, number, finderId);
		return jdbc.queryForObject("SELECT id FROM error_entries WHERE book_id = ? AND number = ?", Long.class,
			bookId, number);
	}

	public long card(long errorEntryId, long authorId, String title) {
		jdbc.update("""
			INSERT INTO cards (error_entry_id, user_id, title, raw_text, created_at, updated_at)
			VALUES (?, ?, ?, 'raw', NOW(), NOW())
			""", errorEntryId, authorId, title);
		return jdbc.queryForObject("SELECT MAX(id) FROM cards", Long.class);
	}

	public long comment(long cardId, long authorId, String content) {
		jdbc.update("INSERT INTO comments (card_id, user_id, content, created_at, updated_at) VALUES (?, ?, ?, NOW(), NOW())",
			cardId, authorId, content);
		return jdbc.queryForObject("SELECT MAX(id) FROM comments", Long.class);
	}
}
