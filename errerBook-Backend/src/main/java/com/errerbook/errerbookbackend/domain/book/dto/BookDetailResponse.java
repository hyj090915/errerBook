package com.errerbook.errerbookbackend.domain.book.dto;

// GET /api/books/{bookId} 오류 목록 화면 상단 제목, 오류 수
public record BookDetailResponse(
		Long bookId,
		String code,
		String name,
		String logoUrl,
		long errorCount
) {
}
