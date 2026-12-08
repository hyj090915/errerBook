package com.errerbook.errerbookbackend.global.common;

// 목록 응답 공통 페이지 정보
public record PageInfo(
		int page,
		int size,
		long totalElements,
		int totalPages
) {
}
