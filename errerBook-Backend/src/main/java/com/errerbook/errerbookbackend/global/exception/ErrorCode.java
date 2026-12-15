package com.errerbook.errerbookbackend.global.exception;

import org.springframework.http.HttpStatus;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

// API 실패 사유 목록. code 값은 enum 이름 그대로 응답에 나감
@Getter
@RequiredArgsConstructor
public enum ErrorCode {

	// 공통
	INVALID_INPUT(HttpStatus.BAD_REQUEST, "요청 값이 올바르지 않습니다."),
	UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "로그인이 필요합니다."),
	INVALID_TOKEN(HttpStatus.UNAUTHORIZED, "로그인 정보가 만료되었거나 올바르지 않습니다. 다시 로그인해 주세요."),
	RESOURCE_NOT_FOUND(HttpStatus.NOT_FOUND, "요청한 주소를 찾을 수 없습니다."),
	METHOD_NOT_ALLOWED(HttpStatus.METHOD_NOT_ALLOWED, "지원하지 않는 요청 방식입니다."),
	INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "서버 오류가 발생했습니다."),

	// 권한
	NOT_AUTHOR(HttpStatus.FORBIDDEN, "작성자만 수정하거나 삭제할 수 있습니다."),

	// 회원
	DUPLICATE_EMAIL(HttpStatus.CONFLICT, "이미 가입된 이메일입니다."),
	DUPLICATE_NICKNAME(HttpStatus.CONFLICT, "이미 사용 중인 닉네임입니다."),
	LOGIN_FAILED(HttpStatus.UNAUTHORIZED, "이메일 또는 비밀번호가 올바르지 않습니다."),

	// 카드
	BOOK_NOT_FOUND(HttpStatus.NOT_FOUND, "도감을 찾을 수 없습니다."),
	ERROR_NOT_FOUND(HttpStatus.NOT_FOUND, "오류를 찾을 수 없습니다."),
	CARD_NOT_FOUND(HttpStatus.NOT_FOUND, "카드를 찾을 수 없습니다."),
	CATEGORY_NOT_FOUND(HttpStatus.BAD_REQUEST, "없는 카테고리입니다."),
	NUMBER_CONFLICT(HttpStatus.CONFLICT, "같은 도감에 등록이 몰렸습니다. 잠시 후 다시 등록해 주세요."),
	SELF_VOTE(HttpStatus.BAD_REQUEST, "자기 카드에는 투표할 수 없습니다."),

	// 댓글
	COMMENT_NOT_FOUND(HttpStatus.NOT_FOUND, "댓글을 찾을 수 없습니다."),

	// 업로드
	INVALID_FILE(HttpStatus.BAD_REQUEST, "jpg, png, webp 형식의 5MB 이하 파일만 올릴 수 있습니다.");

	private final HttpStatus status;
	private final String message;
}
