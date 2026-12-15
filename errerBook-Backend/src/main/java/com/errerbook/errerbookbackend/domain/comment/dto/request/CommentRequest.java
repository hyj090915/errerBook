package com.errerbook.errerbookbackend.domain.comment.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// POST /api/cards/{cardId}/comments 작성, PATCH /api/comments/{commentId} 수정 요청
public record CommentRequest(
		@NotBlank(message = "댓글 내용을 입력해 주세요.")
		@Size(max = 1000, message = "댓글은 1000자 이하로 입력해 주세요.")
		String content
) {
}
