package com.errerbook.errerbookbackend.domain.user.dto.response;

// GET /api/auth/nickname-check 닉네임 사용 가능 여부
public record NicknameCheckResponse(
		boolean available
) {
}
