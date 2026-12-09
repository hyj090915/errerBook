package com.errerbook.errerbookbackend.domain.user;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.assertj.MvcTestResult;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class NicknameCheckApiTests {

	@Autowired
	private MockMvcTester mvc;

	@Autowired
	private JdbcTemplate jdbc;

	@Test
	void unusedNicknameIsAvailable() {
		MvcTestResult result = check("아무도안쓴닉");

		assertThat(result).hasStatus(HttpStatus.OK);
		assertThat(result).bodyJson().extractingPath("$.available").isEqualTo(true);
	}

	@Test
	void takenNicknameIsNotAvailableEvenWithSpaces() {
		jdbc.update("INSERT INTO users (email, password, nickname, created_at) VALUES ('taken@example.org', 'x', '이미있는닉', NOW())");

		assertThat(check("이미있는닉")).bodyJson().extractingPath("$.available").isEqualTo(false);
		assertThat(check("  이미있는닉 ")).bodyJson().extractingPath("$.available").isEqualTo(false);
	}

	@Test
	void invalidNicknameIsRejected() {
		MvcTestResult blank = check("   ");
		assertError(blank, "INVALID_INPUT");
		assertThat(blank).bodyJson().extractingPath("$.message").isEqualTo("닉네임을 입력해 주세요.");

		assertError(check("a"), "INVALID_INPUT");
		assertError(check("가".repeat(21)), "INVALID_INPUT");
		assertError(mvc.get().uri("/api/auth/nickname-check").exchange(), "INVALID_INPUT");
	}

	private MvcTestResult check(String nickname) {
		return mvc.get().uri("/api/auth/nickname-check").param("nickname", nickname).exchange();
	}

	private void assertError(MvcTestResult result, String code) {
		assertThat(result).hasStatus(HttpStatus.BAD_REQUEST);
		assertThat(result).bodyJson().extractingPath("$.code").isEqualTo(code);
	}
}
