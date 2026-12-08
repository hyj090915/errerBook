package com.errerbook.errerbookbackend.domain.user.dto.request;

// POST /api/auth/login 로그인 요청
public record LoginRequest(
		String email,
		String password
) {
}
