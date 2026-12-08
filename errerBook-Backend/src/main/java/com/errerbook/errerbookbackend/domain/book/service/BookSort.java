package com.errerbook.errerbookbackend.domain.book.service;

import java.util.Locale;

import com.errerbook.errerbookbackend.global.exception.BusinessException;
import com.errerbook.errerbookbackend.global.exception.ErrorCode;

// GET /api/books 정렬 기준. errors(오류 많은 순), name(이름순), recent(최근 추가순)
public enum BookSort {
	ERRORS, NAME, RECENT;

	public static BookSort from(String value) {
		try {
			return valueOf(value.toUpperCase(Locale.ROOT));
		} catch (IllegalArgumentException e) {
			throw new BusinessException(ErrorCode.INVALID_INPUT, "sort는 errors, name, recent 중 하나여야 합니다.");
		}
	}
}
