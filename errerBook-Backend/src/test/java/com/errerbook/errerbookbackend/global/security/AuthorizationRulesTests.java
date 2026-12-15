package com.errerbook.errerbookbackend.global.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MvcTestResult;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AuthorizationRulesTests {

	@Autowired
	private MockMvcTester mvc;

	@Test
	void readsAndAuthAreOpen() {
		assertThat(mvc.get().uri("/api/categories")).hasStatusOk();
		assertThat(mvc.get().uri("/api/auth/nickname-check").param("nickname", "열린주소")).hasStatusOk();
	}

	@Test
	void writesNeedLogin() {
		for (MvcTestResult result : new MvcTestResult[] {
			mvc.post().uri("/api/cards/1/comments").contentType(MediaType.APPLICATION_JSON).content("{}").exchange(),
			mvc.put().uri("/api/cards/1/vote").contentType(MediaType.APPLICATION_JSON).content("{}").exchange(),
			mvc.delete().uri("/api/comments/1").exchange(),
			mvc.post().uri("/api/errors").contentType(MediaType.APPLICATION_JSON).content("{}").exchange()
		}) {
			assertThat(result).hasStatus(HttpStatus.UNAUTHORIZED);
			assertThat(result).bodyJson().extractingPath("$.code").isEqualTo("UNAUTHORIZED");
		}
	}

	@Test
	void corsPreflightIsAllowedForFrontOrigin() {
		MvcTestResult result = mvc.options().uri("/api/cards/1/vote")
			.header(HttpHeaders.ORIGIN, "http://localhost:5173")
			.header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "PUT")
			.header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS, "authorization,content-type")
			.exchange();

		assertThat(result).hasStatusOk();
		assertThat(result).headers().hasValue(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "http://localhost:5173");
	}

	@Test
	void corsRejectsUnknownOrigin() {
		MvcTestResult result = mvc.options().uri("/api/cards/1/vote")
			.header(HttpHeaders.ORIGIN, "https://evil.example.com")
			.header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "PUT")
			.exchange();

		assertThat(result).hasStatus(HttpStatus.FORBIDDEN);
	}
}
