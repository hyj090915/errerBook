package com.errerbook.errerbookbackend.domain.errorentry.dto.request;

// POST /api/register/similar 등록 2단계 비슷한 오류 찾기 요청
public record SimilarErrorRequest(
		Long bookId,
		String rawText
) {
}
