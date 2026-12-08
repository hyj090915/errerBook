package com.errerbook.errerbookbackend.domain.book.dto.response;

// GET /api/books 책장 목록 항목
public record BookListItemResponse(
		Long bookId,
		String code,
		String name,
		String logoUrl,
		long errorCount
) {
}
