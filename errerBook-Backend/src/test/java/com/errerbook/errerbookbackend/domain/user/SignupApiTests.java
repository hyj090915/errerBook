package com.errerbook.errerbookbackend.domain.user;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.assertj.MvcTestResult;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class SignupApiTests {

	@Autowired
	private MockMvcTester mvc;

	@Autowired
	private JdbcTemplate jdbc;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Test
	void signupStoresUserWithHashedPassword() {
		assertThat(signup("Signup.Ok@Example.org", "가입테스트", "password123")).hasStatus(HttpStatus.CREATED);

		var row = jdbc.queryForMap("SELECT email, nickname, password FROM users WHERE email = 'signup.ok@example.org'");
		assertThat(row.get("nickname")).isEqualTo("가입테스트");
		String hash = (String) row.get("password");
		assertThat(hash).isNotEqualTo("password123").startsWith("$2");
		assertThat(passwordEncoder.matches("password123", hash)).isTrue();
	}

	@Test
	void duplicateEmailIsRejectedIgnoringCase() {
		signup("dup-email@example.org", "중복메일1", "password123");

		assertError(signup("DUP-EMAIL@example.org", "중복메일2", "password123"),
				HttpStatus.CONFLICT, "DUPLICATE_EMAIL");
	}

	@Test
	void duplicateNicknameIsRejected() {
		signup("dup-nick1@example.org", "중복닉", "password123");

		assertError(signup("dup-nick2@example.org", "중복닉", "password123"),
				HttpStatus.CONFLICT, "DUPLICATE_NICKNAME");
	}

	@Test
	void invalidInputIsRejectedWithFieldMessage() {
		MvcTestResult result = signup("not-an-email", "검증테스트", "password123");
		assertError(result, HttpStatus.BAD_REQUEST, "INVALID_INPUT");
		assertThat(result).bodyJson().extractingPath("$.message").isEqualTo("이메일 형식이 올바르지 않습니다.");

		assertError(signup("short-pw@example.org", "검증테스트", "1234567"), HttpStatus.BAD_REQUEST, "INVALID_INPUT");
		assertError(signup("short-nick@example.org", "a", "password123"), HttpStatus.BAD_REQUEST, "INVALID_INPUT");
		assertError(signup("blank@example.org", "  ", "password123"), HttpStatus.BAD_REQUEST, "INVALID_INPUT");
	}

	private MvcTestResult signup(String email, String nickname, String password) {
		String body = """
				{"email":"%s","nickname":"%s","password":"%s"}
				""".formatted(email, nickname, password);
		return mvc.post().uri("/api/auth/signup")
				.contentType(MediaType.APPLICATION_JSON)
				.content(body)
				.exchange();
	}

	private void assertError(MvcTestResult result, HttpStatus status, String code) {
		assertThat(result).hasStatus(status);
		assertThat(result).bodyJson().extractingPath("$.code").isEqualTo(code);
	}
}
