package com.errerbook.errerbookbackend.domain.vote.dto.request;

import jakarta.validation.constraints.NotNull;

import com.errerbook.errerbookbackend.domain.vote.entity.VoteType;

// PUT /api/cards/{cardId}/vote 좋아요, 싫어요 투표 요청
public record VoteRequest(
		@NotNull(message = "LIKE 또는 DISLIKE를 보내 주세요.")
		VoteType type
) {
}
