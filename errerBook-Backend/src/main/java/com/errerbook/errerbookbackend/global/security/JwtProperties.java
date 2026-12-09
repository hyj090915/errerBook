package com.errerbook.errerbookbackend.global.security;

import java.nio.charset.StandardCharsets;
import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

// errerbook.jwt.* 설정값. 비밀키는 저장소에 두지 않고 .local/jwt.properties 나 환경 변수로 받는다.
@ConfigurationProperties("errerbook.jwt")
public record JwtProperties(
		String secret,
		@DefaultValue("PT2H") Duration accessTokenValidity
) {

	// HS256은 32바이트 이상 키가 필요해서 짧거나 비어 있으면 서버 시작 단계에서 멈춘다.
	public JwtProperties {
		if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < 32) {
			throw new IllegalStateException(
					"errerbook.jwt.secret 이 없거나 32바이트보다 짧습니다. .local/jwt.properties 에 설정하세요.");
		}
	}
}
