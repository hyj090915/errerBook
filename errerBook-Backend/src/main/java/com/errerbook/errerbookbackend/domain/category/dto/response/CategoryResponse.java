package com.errerbook.errerbookbackend.domain.category.dto.response;

// GET /api/categories 필터 칩, 등록 3단계 선택지. 오류 목록, 상세의 category에도 씀
public record CategoryResponse(
		String code,
		String name,
		String colorHex,
		String tintHex
) {
}
