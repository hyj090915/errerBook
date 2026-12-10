package com.errerbook.errerbookbackend.domain.user.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

import com.errerbook.errerbookbackend.domain.user.dto.response.MeResponse;
import com.errerbook.errerbookbackend.domain.user.service.UserService;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

	private final UserService userService;

	// 로그인 필수 주소라 jwt는 항상 있다. subject에 userId가 들어 있다.
	@GetMapping("/me")
	public MeResponse me(@AuthenticationPrincipal Jwt jwt) {
		return userService.getMe(Long.valueOf(jwt.getSubject()));
	}
}
