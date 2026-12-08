package com.errerbook.errerbookbackend.domain.errorentry.service;

import java.util.Locale;

import com.errerbook.errerbookbackend.global.exception.BusinessException;
import com.errerbook.errerbookbackend.global.exception.ErrorCode;

// GET /api/books/{bookId}/errors 정렬 기준. popular(대표 점수), recent(최신), number(도감 번호 오름차순)
public enum ErrorSort {
	POPULAR, RECENT, NUMBER;

	public static ErrorSort from(String value) {
		try {
			return valueOf(value.toUpperCase(Locale.ROOT));
		} catch (IllegalArgumentException e) {
			throw new BusinessException(ErrorCode.INVALID_INPUT, "sort는 popular, recent, number 중 하나여야 합니다.");
		}
	}
}
