package com.errerbook.errerbookbackend.domain.card.dto.request;

// POST /api/uploads/presigned 이미지 업로드 주소 요청. jpg, png, webp, 5MB 이하
public record PresignedUrlRequest(
		String fileName,
		String contentType,
		long size
) {
}
