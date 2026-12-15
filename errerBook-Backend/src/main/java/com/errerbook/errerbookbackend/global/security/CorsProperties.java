package com.errerbook.errerbookbackend.global.security;

import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

// 프론트 주소. 배포 때 errerbook.cors.allowed-origins에 배포 주소를 넣는다.
@ConfigurationProperties("errerbook.cors")
public record CorsProperties(
		@DefaultValue({"http://localhost:5173", "http://localhost:4173"}) List<String> allowedOrigins
) {
}
