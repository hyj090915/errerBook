package com.errerbook.errerbookbackend.domain.user.controller;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

import com.errerbook.errerbookbackend.domain.user.dto.request.LoginRequest;
import com.errerbook.errerbookbackend.domain.user.dto.request.SignupRequest;
import com.errerbook.errerbookbackend.domain.user.dto.response.LoginResponse;
import com.errerbook.errerbookbackend.domain.user.dto.response.NicknameCheckResponse;
import com.errerbook.errerbookbackend.domain.user.service.AuthService;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

	private final AuthService authService;

	@PostMapping("/signup")
	@ResponseStatus(HttpStatus.CREATED)
	public void signup(@Valid @RequestBody SignupRequest request) {
		authService.signup(request);
	}

	@PostMapping("/login")
	public LoginResponse login(@Valid @RequestBody LoginRequest request) {
		return authService.login(request);
	}

	@GetMapping("/nickname-check")
	public NicknameCheckResponse checkNickname(@RequestParam String nickname) {
		return authService.checkNickname(nickname);
	}
}
