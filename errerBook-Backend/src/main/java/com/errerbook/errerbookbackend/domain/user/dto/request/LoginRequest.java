package com.errerbook.errerbookbackend.domain.user.dto.request;

import jakarta.validation.constraints.NotBlank;

// POST /api/auth/login 로그인 요청
public record LoginRequest(
		@NotBlank(message = "이메일을 입력해 주세요.")
		String email,

		@NotBlank(message = "비밀번호를 입력해 주세요.")
		String password
) {
}
