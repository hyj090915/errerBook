package com.errerbook.errerbookbackend.global.security;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@AutoConfigureMockMvc
class JwtAuthenticationTests {

	@Autowired
	private MockMvcTester mvc;

	@Autowired
	private JwtTokenProvider tokenProvider;

	@Autowired
	private JwtEncoder encoder;

	@Autowired
	private JwtDecoder decoder;

	@Test
	void issuedTokenCarriesUserIdAndExpiry() {
		Jwt jwt = decoder.decode(tokenProvider.issue(42L));

		assertThat(jwt.getSubject()).isEqualTo("42");
		assertThat(jwt.getExpiresAt()).isAfter(Instant.now().plus(1, ChronoUnit.HOURS));
	}

	@Test
	void publicApiWorksWithoutToken() {
		assertThat(mvc.get().uri("/api/categories")).hasStatusOk();
	}

	@Test
	void publicApiWorksWithValidToken() {
		assertThat(mvc.get().uri("/api/categories")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenProvider.issue(1L)))
			.hasStatusOk();
	}

	@Test
	void brokenTokenIsRejected() {
		assertInvalidToken("not-a-jwt");
	}

	@Test
	void expiredTokenIsRejected() {
		// 기본 검증기는 시계 오차 60초를 봐주므로 충분히 지난 시각으로 만든다.
		Instant past = Instant.now().minus(10, ChronoUnit.MINUTES);
		JwtClaimsSet claims = JwtClaimsSet.builder()
				.subject("1")
				.issuedAt(past.minus(1, ChronoUnit.HOURS))
				.expiresAt(past)
				.build();
		String token = encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
				.getTokenValue();

		assertInvalidToken(token);
	}

	@Test
	void tokenSignedWithOtherKeyIsRejected() {
		String token = tokenProvider.issue(1L);
		String[] parts = token.split("\\.");
		String forged = parts[0] + "." + parts[1] + "." + "A".repeat(parts[2].length());

		assertInvalidToken(forged);
	}

	private void assertInvalidToken(String token) {
		var result = assertThat(mvc.get().uri("/api/categories")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + token));
		result.hasStatus(HttpStatus.UNAUTHORIZED);
		result.bodyJson().extractingPath("$.code").isEqualTo("INVALID_TOKEN");
		result.bodyJson().extractingPath("$.status").isEqualTo(401);
	}
}
