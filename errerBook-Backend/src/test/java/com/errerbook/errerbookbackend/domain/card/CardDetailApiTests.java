package com.errerbook.errerbookbackend.domain.card;

import jakarta.persistence.EntityManager;
import jakarta.servlet.http.Cookie;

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
class CardDetailApiTests {

	private static final String GUEST_A = "11111111-1111-1111-1111-111111111111";
	private static final String GUEST_B = "22222222-2222-2222-2222-222222222222";

	@Autowired
	private MockMvcTester mvc;

	@Autowired
	private JdbcTemplate jdbc;

	@Autowired
	private EntityManager entities;

	private int entryId;
	private int fullCard;
	private int risingCard;
	private int topCard;

	@BeforeEach
	void createCards() {
		jdbc.update("INSERT INTO users (email, password, nickname, created_at) VALUES ('card-detail@example.org', 'x', 'card-detail', NOW())");
		int userId = id("SELECT id FROM users WHERE nickname = 'card-detail'");
		jdbc.update("INSERT INTO books (code, name, created_at) VALUES ('TCD', '테스트 카드 상세', NOW())");
		int bookId = id("SELECT id FROM books WHERE code = 'TCD'");
		jdbc.update("""
			INSERT INTO error_entries (book_id, number, name, category_id, difficulty, snapshot, snapshot_type,
			    ai_edited, first_finder_id, created_at)
			VALUES (?, 1, '카드 상세 테스트', (SELECT id FROM categories WHERE code = 'RUNTIME'), 'EASY', 's', 'RAW', FALSE, ?, NOW())
			""", bookId, userId);
		entryId = id("SELECT id FROM error_entries WHERE book_id = " + bookId);

		jdbc.update("""
			INSERT INTO cards (error_entry_id, user_id, title, raw_text, stack_trace, code_lang, code, http_method,
			    http_path, http_status, cause, solution, like_count, dislike_count, view_count, score, created_at, updated_at)
			VALUES (?, ?, '모든 값 카드', 'raw text', 'stack', 'java', 'code();', 'POST', '/api/orders', 500,
			    '원인', '해결', 2, 16, 0, 5.0, NOW(), NOW())
			""", entryId, userId);
		fullCard = lastCard();
		jdbc.update("INSERT INTO card_envs (card_id, kind, name, version, sort_order) VALUES (?, 'FRAMEWORK', 'Spring Boot', '4.0', 2), (?, 'LANGUAGE', 'Java', '21', 1)", fullCard, fullCard);
		jdbc.update("INSERT INTO card_steps (card_id, sort_order, content) VALUES (?, 2, '두 번째'), (?, 1, '첫 번째')", fullCard, fullCard);
		jdbc.update("INSERT INTO card_links (card_id, sort_order, url) VALUES (?, 1, 'https://example.org/doc')", fullCard);
		jdbc.update("INSERT INTO card_images (card_id, s3_key, sort_order) VALUES (?, 'cards/test-1.png', 1)", fullCard);

		// 대표 카드(점수 8)와, 조회 10회에 닿으면 점수가 2*2 + ln(11) = 6.39에서 8을 넘게 될 카드
		jdbc.update("""
			INSERT INTO cards (error_entry_id, user_id, title, raw_text, like_count, view_count, score, created_at, updated_at)
			VALUES (?, ?, '대표 카드', 'raw', 3, 100, 8.0, NOW(), NOW())
			""", entryId, userId);
		topCard = lastCard();
		jdbc.update("""
			INSERT INTO cards (error_entry_id, user_id, title, raw_text, like_count, view_count, score, created_at, updated_at)
			VALUES (?, ?, '올라갈 카드', 'raw', 3, 9, 0.0, NOW(), NOW())
			""", entryId, userId);
		risingCard = lastCard();
		jdbc.update("UPDATE error_entries SET representative_card_id = ?, representative_score = 8 WHERE id = ?", topCard, entryId);
	}

	@Test
	void returnsFullCardBody() {
		var body = assertThat(mvc.get().uri("/api/cards/{id}", fullCard).cookie(new Cookie("guest_key", GUEST_A)))
			.hasStatusOk().bodyJson();
		body.extractingPath("$.title").isEqualTo("모든 값 카드");
		body.extractingPath("$.http.method").isEqualTo("POST");
		body.extractingPath("$.http.status").isEqualTo(500);
		body.extractingPath("$.envs[*].name").asArray().containsExactly("Java", "Spring Boot");
		body.extractingPath("$.steps").asArray().containsExactly("첫 번째", "두 번째");
		body.extractingPath("$.links").asArray().containsExactly("https://example.org/doc");
		body.extractingPath("$.imageUrls").asArray().containsExactly("cards/test-1.png");
		body.extractingPath("$.author.nickname").isEqualTo("card-detail");
		body.extractingPath("$.folded").isEqualTo(true);
		body.extractingPath("$.myVote").isNull();
		body.extractingPath("$.isMine").isEqualTo(false);
	}

	@Test
	void countsOneViewPerGuestPerDay() {
		assertThat(mvc.get().uri("/api/cards/{id}", fullCard).cookie(new Cookie("guest_key", GUEST_A)))
			.hasStatusOk().bodyJson().extractingPath("$.viewCount").isEqualTo(1);
		assertThat(mvc.get().uri("/api/cards/{id}", fullCard).cookie(new Cookie("guest_key", GUEST_A)))
			.hasStatusOk().bodyJson().extractingPath("$.viewCount").isEqualTo(1);
		assertThat(mvc.get().uri("/api/cards/{id}", fullCard).cookie(new Cookie("guest_key", GUEST_B)))
			.hasStatusOk().bodyJson().extractingPath("$.viewCount").isEqualTo(2);
	}

	@Test
	void issuesGuestCookieWhenMissingOrMalformed() {
		var first = mvc.get().uri("/api/cards/{id}", fullCard).exchange();
		assertThat(first).hasStatusOk().cookies().containsCookie("guest_key");
		assertThat(first.getResponse().getHeader("Set-Cookie")).contains("HttpOnly");

		assertThat(mvc.get().uri("/api/cards/{id}", fullCard).cookie(new Cookie("guest_key", "not-a-uuid")))
			.hasStatusOk().cookies().containsCookie("guest_key");
		assertThat(mvc.get().uri("/api/cards/{id}", fullCard).cookie(new Cookie("guest_key", GUEST_A)))
			.hasStatusOk().cookies().doesNotContainCookie("guest_key");
	}

	@Test
	void recalculatesScoreAndRepresentativeWhenViewThresholdIsReached() {
		assertThat(mvc.get().uri("/api/cards/{id}", risingCard).cookie(new Cookie("guest_key", GUEST_A)))
			.hasStatusOk().bodyJson().extractingPath("$.viewCount").isEqualTo(10);
		// 테스트 트랜잭션은 커밋하지 않으므로 JPA 변경을 DB에 반영한 뒤 확인
		entities.flush();

		double score = jdbc.queryForObject("SELECT score FROM cards WHERE id = ?", Double.class, risingCard);
		assertThat(score).isCloseTo(6 + Math.log(11), org.assertj.core.data.Offset.offset(0.0001));
		assertThat(jdbc.queryForObject("SELECT representative_card_id FROM error_entries WHERE id = ?",
			Integer.class, entryId)).isEqualTo(risingCard);
	}

	@Test
	void keepsScoreBetweenThresholds() {
		assertThat(mvc.get().uri("/api/cards/{id}", topCard).cookie(new Cookie("guest_key", GUEST_A)))
			.hasStatusOk().bodyJson().extractingPath("$.viewCount").isEqualTo(101);
		assertThat(jdbc.queryForObject("SELECT score FROM cards WHERE id = ?", Double.class, topCard)).isEqualTo(8.0);
	}

	@Test
	void missingOrDeletedCardIsNotFound() {
		jdbc.update("UPDATE cards SET deleted_at = NOW() WHERE id = ?", fullCard);
		assertThat(mvc.get().uri("/api/cards/{id}", fullCard))
			.hasStatus(HttpStatus.NOT_FOUND).bodyJson().extractingPath("$.code").isEqualTo("CARD_NOT_FOUND");
		assertThat(mvc.get().uri("/api/cards/{id}", Integer.MAX_VALUE))
			.hasStatus(HttpStatus.NOT_FOUND).bodyJson().extractingPath("$.code").isEqualTo("CARD_NOT_FOUND");
	}

	private int lastCard() {
		return id("SELECT MAX(id) FROM cards WHERE error_entry_id = " + entryId);
	}

	private int id(String sql) {
		return jdbc.queryForObject(sql, Integer.class);
	}
}
