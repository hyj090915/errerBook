package com.errerbook.errerbookbackend.domain.comment.dto;

import java.time.LocalDateTime;

import com.errerbook.errerbookbackend.domain.user.dto.AuthorResponse;

// GET /api/cards/{cardId}/comments 댓글 항목
public record CommentResponse(
		Long commentId,
		String content,
		AuthorResponse author,
		LocalDateTime createdAt,
		LocalDateTime updatedAt,
		boolean isMine
) {
}
