package com.errerbook.errerbookbackend.domain.comment.dto.request;

// POST /api/cards/{cardId}/comments 작성, PATCH /api/comments/{commentId} 수정 요청
public record CommentRequest(
		String content
) {
}
