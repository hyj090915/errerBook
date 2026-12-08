package com.errerbook.errerbookbackend.domain.errorentry.dto.response;

import com.errerbook.errerbookbackend.domain.card.entity.RawType;
import com.errerbook.errerbookbackend.domain.category.dto.response.CategoryResponse;
import com.errerbook.errerbookbackend.domain.errorentry.entity.Difficulty;
import com.errerbook.errerbookbackend.domain.user.dto.response.AuthorResponse;

// GET /api/books/{bookId}/errors 오류 목록 항목
public record ErrorListItemResponse(
		Long errorId,
		String code,
		String name,
		CategoryResponse category,
		Difficulty difficulty,
		String fixedValue,
		String snapshot,
		RawType snapshotType,
		AuthorResponse firstFinder,
		long cardCount,
		Representative rep
) {

	// 대표 카드 요약. 카드 0장이면 rep = null
	public record Representative(
			int likeCount,
			int viewCount,
			String causeSummary
	) {
	}
}
