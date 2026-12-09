package com.errerbook.errerbookbackend.global.security;

import java.io.IOException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import com.errerbook.errerbookbackend.global.exception.ErrorCode;
import com.errerbook.errerbookbackend.global.exception.ErrorResponse;

import lombok.RequiredArgsConstructor;
import tools.jackson.databind.json.JsonMapper;

// 인증 실패도 공통 에러 응답 {status, code, message}로 내려준다.
// 토큰이 잘못되거나 만료되면 INVALID_TOKEN, 토큰 없이 로그인 필요한 곳에 오면 UNAUTHORIZED.
@Component
@RequiredArgsConstructor
public class JsonAuthenticationEntryPoint implements AuthenticationEntryPoint {

	private final JsonMapper jsonMapper;

	@Override
	public void commence(HttpServletRequest request, HttpServletResponse response,
			AuthenticationException exception) throws IOException {
		ErrorCode errorCode = exception instanceof OAuth2AuthenticationException
				? ErrorCode.INVALID_TOKEN
				: ErrorCode.UNAUTHORIZED;
		response.setStatus(errorCode.getStatus().value());
		response.setContentType(MediaType.APPLICATION_JSON_VALUE);
		response.setCharacterEncoding("UTF-8");
		jsonMapper.writeValue(response.getOutputStream(), ErrorResponse.of(errorCode));
	}
}
