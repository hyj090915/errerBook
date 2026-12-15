package com.errerbook.errerbookbackend.domain.errorentry;

import java.util.Map;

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
class ErrorCreateApiTests {

	private static final String FULL_CARD = """
		{
		  "title": "Bean 생성 실패 정리",
		  "rawType": "RAW",
		  "rawText": "Application run failed\\norg.springframework.beans.factory.BeanCreationException: Error creating bean",
		  "stackTrace": "at org.example.Main.main(Main.java:10)",
		  "codeLang": "java",
		  "http": {"method": "POST", "path": "/api/orders", "status": 500},
		  "cause": "생성자 순환 참조",
		  "solution": "의존 방향을 바꿈",
		  "envs": [{"kind": "LANGUAGE", "name": "Java", "version": "21"}, {"kind": "FRAMEWORK", "name": "Spring Boot", "version": "4.0"}],
		  "steps": ["서버 실행", "로그 확인"],
		  "links": ["https://docs.spring.io"],
		  "imageKeys": ["cards/create-test-1.png"]
		}
		""";

	@Autowired
	private MockMvcTester mvc;

	@Autowired
	private JdbcTemplate jdbc;

	@Autowired
	private JwtTokenProvider tokens;

	@Autowired
	private EntityManager entities;

	private long userId;
	private long bookId;

	@BeforeEach
	void setUp() {
		TestFixtures fixtures = new TestFixtures(jdbc);
		userId = fixtures.user("create-user");
		bookId = fixtures.book("TEC");
		fixtures.errorEntry(bookId, 4, userId);
	}

	@Test
	void createsErrorWithFirstCard() {
		MvcTestResult result = create(request(bookId, "\"RUNTIME\"", "\"MEDIUM\"", FULL_CARD));

		assertThat(result).hasStatus(HttpStatus.CREATED);
		var body = assertThat(result).bodyJson();
		body.extractingPath("$.code").isEqualTo("TEC-005");
		entities.flush();

		Map<String, Object> entry = jdbc.queryForMap("""
			SELECT e.id, e.number, e.name, e.fixed_value, e.difficulty, e.snapshot, e.snapshot_type, e.ai_confidence,
			    e.ai_edited, e.first_finder_id, e.representative_card_id, c.code AS category
			FROM error_entries e JOIN categories c ON c.id = e.category_id
			WHERE e.book_id = ? AND e.number = 5
			""", bookId);
		assertThat(entry.get("name")).isEqualTo("Bean 생성 실패");
		assertThat(entry.get("category")).isEqualTo("RUNTIME");
		assertThat(entry.get("difficulty")).isEqualTo("MEDIUM");
		assertThat(entry.get("fixed_value")).isEqualTo("BeanCreationException");
		assertThat(entry.get("snapshot"))
			.isEqualTo("org.springframework.beans.factory.BeanCreationException: Error creating bean");
		assertThat(entry.get("snapshot_type")).isEqualTo("RAW");
		assertThat(entry.get("ai_confidence").toString()).isEqualTo("0.85");
		assertThat(entry.get("ai_edited")).isEqualTo(true);
		assertThat(((Number) entry.get("first_finder_id")).longValue()).isEqualTo(userId);

		long cardId = ((Number) entry.get("representative_card_id")).longValue();
		body.extractingPath("$.cardId").asNumber().isEqualTo((int) cardId);
		body.extractingPath("$.errorId").asNumber().isEqualTo(((Number) entry.get("id")).intValue());

		var card = assertThat(mvc.get().uri("/api/cards/{id}", cardId)).hasStatusOk().bodyJson();
		card.extractingPath("$.title").isEqualTo("Bean 생성 실패 정리");
		card.extractingPath("$.http.status").isEqualTo(500);
		card.extractingPath("$.envs[*].name").asArray().containsExactly("Java", "Spring Boot");
		card.extractingPath("$.steps").asArray().containsExactly("서버 실행", "로그 확인");
		card.extractingPath("$.links").asArray().containsExactly("https://docs.spring.io");
		card.extractingPath("$.imageUrls").asArray().hasSize(1);
		card.extractingPath("$.author.nickname").isEqualTo("create-user");
	}

	@Test
	void firstErrorOfBookGetsNumberOne() {
		long emptyBook = new TestFixtures(jdbc).book("TEM");
		MvcTestResult result = create(request(emptyBook, "\"RUNTIME\"", "\"EASY\"", minimalCard()));

		assertThat(result).hasStatus(HttpStatus.CREATED);
		assertThat(result).bodyJson().extractingPath("$.code").isEqualTo("TEM-001");
	}

	@Test
	void rejectsBadInput() {
		assertError(create(request(bookId, "\"RUNTIME\"", "null", minimalCard())), HttpStatus.BAD_REQUEST, "INVALID_INPUT");
		assertError(create(request(bookId, "\"NOPE\"", "\"EASY\"", minimalCard())), HttpStatus.BAD_REQUEST, "CATEGORY_NOT_FOUND");
		assertError(create(request(999_999L, "\"RUNTIME\"", "\"EASY\"", minimalCard())), HttpStatus.NOT_FOUND, "BOOK_NOT_FOUND");

		String noTitle = minimalCard().replace("\"title\": \"제목\"", "\"title\": \" \"");
		MvcTestResult result = create(request(bookId, "\"RUNTIME\"", "\"EASY\"", noTitle));
		assertError(result, HttpStatus.BAD_REQUEST, "INVALID_INPUT");
		assertThat(result).bodyJson().extractingPath("$.message").isEqualTo("카드 제목을 입력해 주세요.");

		String fourImages = minimalCard().replace("}", ", \"imageKeys\": [\"a\", \"b\", \"c\", \"d\"]}");
		assertError(create(request(bookId, "\"RUNTIME\"", "\"EASY\"", fourImages)), HttpStatus.BAD_REQUEST, "INVALID_INPUT");

		String sameImage = minimalCard().replace("}", ", \"imageKeys\": [\"a\", \"a\"]}");
		assertError(create(request(bookId, "\"RUNTIME\"", "\"EASY\"", sameImage)), HttpStatus.BAD_REQUEST, "INVALID_INPUT");

		assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM error_entries WHERE book_id = ?", Integer.class, bookId))
			.isEqualTo(1);
	}

	private static String request(long book, String category, String difficulty, String card) {
		return """
			{"bookId": %d, "name": " Bean 생성 실패 ", "categoryCode": %s, "fixedValue": "BeanCreationException",
			 "difficulty": %s, "aiConfidence": 0.85, "aiEdited": true, "card": %s}
			""".formatted(book, category, difficulty, card);
	}

	private static String minimalCard() {
		return "{\"title\": \"제목\", \"rawType\": \"SYMPTOM\", \"rawText\": \"버튼이 안 눌림\"}";
	}

	private MvcTestResult create(String body) {
		return mvc.post().uri("/api/errors")
			.header(HttpHeaders.AUTHORIZATION, "Bearer " + tokens.issue(userId))
			.contentType(MediaType.APPLICATION_JSON)
			.content(body)
			.exchange();
	}

	private static void assertError(MvcTestResult result, HttpStatus status, String code) {
		assertThat(result).hasStatus(status);
		assertThat(result).bodyJson().extractingPath("$.code").isEqualTo(code);
	}
}
