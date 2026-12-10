package com.errerbook.errerbookbackend.domain.user;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.web.servlet.assertj.MvcTestResult;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.transaction.annotation.Transactional;

import com.jayway.jsonpath.JsonPath;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class LoginApiTests {

	@Autowired
	private MockMvcTester mvc;

	@Autowired
	private JdbcTemplate jdbc;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private JwtDecoder jwtDecoder;

	private Long userId;

	@BeforeEach
	void createUser() {
		jdbc.update("INSERT INTO users (email, password, nickname, created_at) VALUES (?, ?, ?, NOW())",
				"login@example.org", passwordEncoder.encode("password123"), "로그인테스트");
		userId = jdbc.queryForObject("SELECT id FROM users WHERE email = 'login@example.org'", Long.class);
	}

	@Test
	void loginIssuesTokenForUser() throws Exception {
		MvcTestResult result = login("login@example.org", "password123");

		assertThat(result).hasStatus(HttpStatus.OK);
		String token = JsonPath.read(result.getResponse().getContentAsString(), "$.accessToken");
		assertThat(jwtDecoder.decode(token).getSubject()).isEqualTo(String.valueOf(userId));
	}

	@Test
	void emailIsMatchedIgnoringCaseAndSpaces() {
		assertThat(login("  LOGIN@Example.org ", "password123")).hasStatus(HttpStatus.OK);
	}

	@Test
	void wrongPasswordAndUnknownEmailGiveSameError() {
		MvcTestResult wrongPassword = login("login@example.org", "wrong-password");
		MvcTestResult unknownEmail = login("nobody@example.org", "password123");

		for (MvcTestResult result : new MvcTestResult[] {wrongPassword, unknownEmail}) {
			assertThat(result).hasStatus(HttpStatus.UNAUTHORIZED);
			assertThat(result).bodyJson().extractingPath("$.code").isEqualTo("LOGIN_FAILED");
			assertThat(result).bodyJson().extractingPath("$.message").isEqualTo("이메일 또는 비밀번호가 올바르지 않습니다.");
		}
	}

	@Test
	void blankInputIsRejected() {
		MvcTestResult result = login("", "password123");

		assertThat(result).hasStatus(HttpStatus.BAD_REQUEST);
		assertThat(result).bodyJson().extractingPath("$.code").isEqualTo("INVALID_INPUT");
		assertThat(login("login@example.org", "")).hasStatus(HttpStatus.BAD_REQUEST);
	}

	private MvcTestResult login(String email, String password) {
		String body = """
				{"email":"%s","password":"%s"}
				""".formatted(email, password);
		return mvc.post().uri("/api/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content(body)
				.exchange();
	}
}
