package com.errerbook.errerbookbackend.domain.errorentry.dto.response;

import java.time.LocalDateTime;
import java.util.List;

import com.errerbook.errerbookbackend.domain.card.entity.RawType;
import com.errerbook.errerbookbackend.domain.category.dto.response.CategoryResponse;
import com.errerbook.errerbookbackend.domain.errorentry.entity.Difficulty;
import com.errerbook.errerbookbackend.domain.user.dto.response.AuthorResponse;

// GET /api/errors/{errorId} 오류 상세. 카드 본문은 GET /api/cards/{cardId}로 따로 받음
public record ErrorDetailResponse(
		ErrorInfo error,
		BookInfo book,
		Long representativeCardId,
		List<CardSummary> cards,
		List<SimilarError> similarErrors
) {

	// 오류 정보. 목록 항목 필드(대표 카드 요약 rep 포함, 0장이면 null) + 발견일
	public record ErrorInfo(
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
			ErrorListItemResponse.Representative rep,
			LocalDateTime createdAt
	) {
	}

	// 오류가 속한 도감 책
	public record BookInfo(
			Long id,
			String name,
			String code
	) {
	}

	// 카드 덱에 보이는 카드 요약
	public record CardSummary(
			Long cardId,
			String title,
			AuthorResponse author,
			int likeCount,
			String causeSummary,
			String solutionSummary,
			boolean folded
	) {
	}

	// 같은 책의 비슷한 오류
	public record SimilarError(
			Long errorId,
			String code,
			String name
	) {
	}
}
