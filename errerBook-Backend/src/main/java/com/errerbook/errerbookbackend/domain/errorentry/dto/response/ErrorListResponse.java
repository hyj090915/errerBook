package com.errerbook.errerbookbackend.domain.errorentry.dto.response;

import java.util.List;

import com.errerbook.errerbookbackend.global.common.PageInfo;

// GET /api/books/{bookId}/errors 목록 전체 응답. 검색 메타는 프론트 계약대로 최상위에 둔다.
// recognizedFixedValue: 검색어에서 뽑은 고정 값, fixedMatchCount: 고정 값이 일치한 오류 수,
// similarCount: 고정 값은 다르지만 FULLTEXT로 찾은 오류 수
public record ErrorListResponse(
		List<ErrorListItemResponse> content,
		String recognizedFixedValue,
		long fixedMatchCount,
		long similarCount,
		PageInfo page
) {
}
