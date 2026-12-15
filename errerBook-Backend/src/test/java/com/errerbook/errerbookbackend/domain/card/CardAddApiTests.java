package com.errerbook.errerbookbackend.domain.card;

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
class CardAddApiTests {

	@Autowired
	private MockMvcTester mvc;

	@Autowired
	private JdbcTemplate jdbc;

	@Autowired
	private JwtTokenProvider tokens;

	@Autowired
	private EntityManager entities;

	private long finder;
	private long helper;
	private long entry;

	@BeforeEach
	void setUp() {
		TestFixtures fixtures = new TestFixtures(jdbc);
		finder = fixtures.user("add-finder");
		helper = fixtures.user("add-helper");
		entry = fixtures.errorEntry(fixtures.book("TCA"), 1, finder);
	}

	@Test
	void addsCardToEmptyErrorAndBecomesRepresentative() {
		MvcTestResult result = add(entry, helper, """
			{"title": "내 정리", "rawType": "SYMPTOM", "rawText": "화면이 하얗게 나옴",
			 "steps": ["새로고침", "콘솔 확인"], "imageKeys": ["cards/add-test-1.png"]}
			""");

		assertThat(result).hasStatus(HttpStatus.CREATED);
		long cardId = jdbc.queryForObject("SELECT MAX(id) FROM cards", Long.class);
		assertThat(result).bodyJson().extractingPath("$.cardId").asNumber().isEqualTo((int) cardId);
		entities.flush();

		assertThat(jdbc.queryForObject("SELECT representative_card_id FROM error_entries WHERE id = ?", Long.class, entry))
			.isEqualTo(cardId);
		var card = assertThat(mvc.get().uri("/api/cards/{id}", cardId)).hasStatusOk().bodyJson();
		card.extractingPath("$.author.nickname").isEqualTo("add-helper");
		card.extractingPath("$.rawType").isEqualTo("SYMPTOM");
		card.extractingPath("$.steps").asArray().containsExactly("새로고침", "콘솔 확인");
		card.extractingPath("$.imageUrls").asArray().hasSize(1);

		assertThat(mvc.get().uri("/api/errors/{id}", entry))
			.hasStatusOk().bodyJson().extractingPath("$.cards[*].title").asArray().containsExactly("내 정리");
	}

	@Test
	void rejectsMissingErrorAndBadCard() {
		MvcTestResult missing = add(999_999L, helper, "{\"title\": \"t\", \"rawType\": \"RAW\", \"rawText\": \"r\"}");
		assertThat(missing).hasStatus(HttpStatus.NOT_FOUND);
		assertThat(missing).bodyJson().extractingPath("$.code").isEqualTo("ERROR_NOT_FOUND");

		MvcTestResult noRaw = add(entry, helper, "{\"title\": \"t\", \"rawType\": \"RAW\"}");
		assertThat(noRaw).hasStatus(HttpStatus.BAD_REQUEST);
		assertThat(noRaw).bodyJson().extractingPath("$.message").isEqualTo("오류 원문이나 증상을 입력해 주세요.");
	}

	@Test
	void needsLogin() {
		assertThat(mvc.post().uri("/api/errors/{id}/cards", entry)
			.contentType(MediaType.APPLICATION_JSON)
			.content("{\"title\": \"t\", \"rawType\": \"RAW\", \"rawText\": \"r\"}"))
			.hasStatus(HttpStatus.UNAUTHORIZED);
	}

	private MvcTestResult add(long errorId, long userId, String body) {
		return mvc.post().uri("/api/errors/{id}/cards", errorId)
			.header(HttpHeaders.AUTHORIZATION, "Bearer " + tokens.issue(userId))
			.contentType(MediaType.APPLICATION_JSON)
			.content(body)
			.exchange();
	}
}
