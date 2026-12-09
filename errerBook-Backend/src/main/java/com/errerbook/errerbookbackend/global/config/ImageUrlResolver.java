package com.errerbook.errerbookbackend.global.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

// S3 키를 공개 이미지 주소로 바꾼다. S3 연동 전이라 기본값이 비어 있으면 키를 그대로 돌려준다.
@Component
public class ImageUrlResolver {

	private final String baseUrl;

	public ImageUrlResolver(@Value("${errerbook.image.base-url:}") String baseUrl) {
		this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
	}

	public String toUrl(String s3Key) {
		return baseUrl.isEmpty() ? s3Key : baseUrl + "/" + s3Key;
	}
}
