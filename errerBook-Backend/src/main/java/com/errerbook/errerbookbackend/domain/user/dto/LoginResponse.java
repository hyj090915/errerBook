package com.errerbook.errerbookbackend.domain.user.dto;

// POST /api/auth/login 로그인 응답. Authorization: Bearer 헤더에 넣을 토큰
public record LoginResponse(
		String accessToken
) {
}
