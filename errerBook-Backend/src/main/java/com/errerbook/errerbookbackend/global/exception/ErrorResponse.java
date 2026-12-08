package com.errerbook.errerbookbackend.global.exception;

// 모든 API 공통 에러 응답. 예 CARD_NOT_FOUND, NOT_AUTHOR, SELF_VOTE
public record ErrorResponse(
		int status,
		String code,
		String message
) {

	public static ErrorResponse of(ErrorCode errorCode) {
		return of(errorCode, errorCode.getMessage());
	}

	public static ErrorResponse of(ErrorCode errorCode, String message) {
		return new ErrorResponse(errorCode.getStatus().value(), errorCode.name(), message);
	}
}
