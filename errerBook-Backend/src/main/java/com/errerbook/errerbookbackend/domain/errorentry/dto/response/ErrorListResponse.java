package com.errerbook.errerbookbackend.domain.errorentry.dto.response;

import java.util.List;

// GET /api/books/{bookId}/errors 목록 전체 응답
public record ErrorListResponse(
		List<ErrorListItemResponse> content,
		ErrorListMeta meta
) {
}
