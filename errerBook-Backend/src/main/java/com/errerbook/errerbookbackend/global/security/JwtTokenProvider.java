package com.errerbook.errerbookbackend.global.security;

import java.time.Instant;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;

// 로그인 성공 때 줄 Access 토큰을 만든다. subject에 userId를 넣는다.
@Component
@RequiredArgsConstructor
public class JwtTokenProvider {

	private final JwtEncoder encoder;
	private final JwtProperties properties;

	public String issue(Long userId) {
		Instant now = Instant.now();
		JwtClaimsSet claims = JwtClaimsSet.builder()
				.subject(String.valueOf(userId))
				.issuedAt(now)
				.expiresAt(now.plus(properties.accessTokenValidity()))
				.build();
		// HMAC 키는 헤더에 알고리즘을 직접 적어야 인코더가 키를 고른다.
		JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
		return encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
	}
}
