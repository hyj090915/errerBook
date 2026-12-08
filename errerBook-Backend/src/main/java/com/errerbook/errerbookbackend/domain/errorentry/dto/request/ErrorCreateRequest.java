package com.errerbook.errerbookbackend.domain.errorentry.dto.request;

import java.math.BigDecimal;

import com.errerbook.errerbookbackend.domain.card.dto.request.CardRequest;
import com.errerbook.errerbookbackend.domain.errorentry.entity.Difficulty;

// POST /api/errors 새 오류와 첫 카드 등록 요청
public record ErrorCreateRequest(
		Long bookId,
		String name,
		String categoryCode,
		String fixedValue,
		Difficulty difficulty,
		BigDecimal aiConfidence,
		boolean aiEdited,
		CardRequest card
) {
}
