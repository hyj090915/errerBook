package com.errerbook.errerbookbackend.domain.errorentry.dto.response;

import com.errerbook.errerbookbackend.domain.category.dto.response.CategoryResponse;
import com.errerbook.errerbookbackend.domain.errorentry.entity.Difficulty;

// POST /api/register/similar 등록 2단계 비슷한 오류 항목. 최대 3개
public record SimilarErrorResponse(
		Long errorId,
		String code,
		String name,
		CategoryResponse category,
		Difficulty difficulty,
		long cardCount,
		boolean fixedMatch
) {
}
