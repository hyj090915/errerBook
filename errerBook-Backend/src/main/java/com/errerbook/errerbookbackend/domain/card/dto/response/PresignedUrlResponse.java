package com.errerbook.errerbookbackend.domain.card.dto.response;

import com.errerbook.errerbookbackend.domain.card.dto.request.CardRequest;

// POST /api/uploads/presigned 이미지 업로드 주소 응답. s3Key는 CardRequest.imageKeys에 넣음
public record PresignedUrlResponse(
		String uploadUrl,
		String s3Key
) {
}
