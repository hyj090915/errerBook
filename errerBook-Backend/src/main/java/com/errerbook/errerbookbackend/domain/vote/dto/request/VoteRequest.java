package com.errerbook.errerbookbackend.domain.vote.dto.request;

import com.errerbook.errerbookbackend.domain.vote.entity.VoteType;

// PUT /api/cards/{cardId}/vote 좋아요, 싫어요 투표 요청
public record VoteRequest(
		VoteType type
) {
}
