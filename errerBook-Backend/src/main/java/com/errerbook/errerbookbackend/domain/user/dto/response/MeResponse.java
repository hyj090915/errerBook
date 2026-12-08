package com.errerbook.errerbookbackend.domain.user.dto.response;

// GET /api/users/me 헤더 로그인 상태 표시용 내 정보
public record MeResponse(
		Long userId,
		String email,
		String nickname
) {
}
