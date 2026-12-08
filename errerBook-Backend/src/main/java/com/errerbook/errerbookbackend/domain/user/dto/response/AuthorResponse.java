package com.errerbook.errerbookbackend.domain.user.dto.response;

// 카드 작성자, 댓글 작성자, 최초 발견자 표시용 사용자 요약
public record AuthorResponse(
		Long userId,
		String nickname
) {
}
