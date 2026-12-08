package com.errerbook.errerbookbackend.global.exception;

import lombok.Getter;

// 서비스에서 규칙 위반을 알릴 때 던지는 예외. 예 throw new BusinessException(ErrorCode.CARD_NOT_FOUND)
@Getter
public class BusinessException extends RuntimeException {

	private final ErrorCode errorCode;

	public BusinessException(ErrorCode errorCode) {
		super(errorCode.getMessage());
		this.errorCode = errorCode;
	}

	// 기본 메시지 대신 상황에 맞는 메시지를 보낼 때
	public BusinessException(ErrorCode errorCode, String message) {
		super(message);
		this.errorCode = errorCode;
	}
}
