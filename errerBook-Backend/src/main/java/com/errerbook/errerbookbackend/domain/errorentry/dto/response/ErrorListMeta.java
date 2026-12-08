package com.errerbook.errerbookbackend.domain.errorentry.dto.response;

import com.errerbook.errerbookbackend.global.common.PageInfo;

// GET /api/books/{bookId}/errors 목록 메타. 검색어에서 뽑은 고정 값과 매칭 수
public record ErrorListMeta(
		String recognizedFixedValue,
		long fixedMatchCount,
		long similarCount,
		PageInfo page
) {
}
