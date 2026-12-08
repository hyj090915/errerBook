package com.errerbook.errerbookbackend.domain.user.dto.request;

// POST /api/auth/signup 회원가입 요청
public record SignupRequest(
		String email,
		String nickname,
		String password
) {
}
