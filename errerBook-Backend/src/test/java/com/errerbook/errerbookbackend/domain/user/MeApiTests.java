package com.errerbook.errerbookbackend.domain.user;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.assertj.MvcTestResult;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.transaction.annotation.Transactional;

import com.errerbook.errerbookbackend.global.security.JwtTokenProvider;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class MeApiTests {

	@Autowired
	private MockMvcTester mvc;

	@Autowired
	private JdbcTemplate jdbc;

	@Autowired
	private JwtTokenProvider jwtTokenProvider;

	private Long userId;

	@BeforeEach
	void createUser() {
		jdbc.update("INSERT INTO users (email, password, nickname, created_at) VALUES ('me@example.org', 'x', '내정보테스트', NOW())");
		userId = jdbc.queryForObject("SELECT id FROM users WHERE email = 'me@example.org'", Long.class);
	}

	@Test
	void returnsLoggedInUser() {
		MvcTestResult result = me(jwtTokenProvider.issue(userId));

		assertThat(result).hasStatus(HttpStatus.OK);
		assertThat(result).bodyJson().extractingPath("$.userId").asNumber().isEqualTo(userId.intValue());
		assertThat(result).bodyJson().extractingPath("$.email").isEqualTo("me@example.org");
		assertThat(result).bodyJson().extractingPath("$.nickname").isEqualTo("내정보테스트");
	}

	@Test
	void noTokenIsUnauthorized() {
		MvcTestResult result = mvc.get().uri("/api/users/me").exchange();

		assertThat(result).hasStatus(HttpStatus.UNAUTHORIZED);
		assertThat(result).bodyJson().extractingPath("$.code").isEqualTo("UNAUTHORIZED");
	}

	@Test
	void tokenOfMissingUserIsInvalid() {
		MvcTestResult result = me(jwtTokenProvider.issue(userId + 100_000));

		assertThat(result).hasStatus(HttpStatus.UNAUTHORIZED);
		assertThat(result).bodyJson().extractingPath("$.code").isEqualTo("INVALID_TOKEN");
	}

	private MvcTestResult me(String token) {
		return mvc.get().uri("/api/users/me")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
				.exchange();
	}
}
