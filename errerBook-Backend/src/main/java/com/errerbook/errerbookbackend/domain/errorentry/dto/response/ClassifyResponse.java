package com.errerbook.errerbookbackend.domain.errorentry.dto.response;

import java.math.BigDecimal;

import com.errerbook.errerbookbackend.domain.errorentry.entity.Difficulty;

// POST /api/register/classify 등록 3단계 AI 분류 결과. 요청 본문은 CardRequest
public record ClassifyResponse(
		String name,
		String categoryCode,
		String fixedValue,
		Difficulty difficulty,
		BigDecimal confidence,
		boolean fallback
) {
}
