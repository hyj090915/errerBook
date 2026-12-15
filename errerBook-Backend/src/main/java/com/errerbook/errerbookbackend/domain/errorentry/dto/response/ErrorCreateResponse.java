package com.errerbook.errerbookbackend.domain.errorentry.dto.response;

// POST /api/errors 응답. 등록 뒤 상세 화면으로 이동할 때 쓴다. code는 SPR-012 모양
public record ErrorCreateResponse(
		Long errorId,
		String code,
		Long cardId
) {
}
