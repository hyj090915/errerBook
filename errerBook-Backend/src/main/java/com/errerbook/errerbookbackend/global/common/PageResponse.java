package com.errerbook.errerbookbackend.global.common;

import java.util.List;

// 목록 응답 공통 래퍼. GET /api/books, GET /api/cards/{cardId}/comments
public record PageResponse<T>(
		List<T> content,
		PageInfo page
) {
}
