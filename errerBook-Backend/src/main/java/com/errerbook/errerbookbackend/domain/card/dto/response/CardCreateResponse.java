package com.errerbook.errerbookbackend.domain.card.dto.response;

// POST /api/errors/{errorId}/cards 응답. 추가한 카드를 바로 열 때 쓴다
public record CardCreateResponse(
		Long cardId
) {
}
