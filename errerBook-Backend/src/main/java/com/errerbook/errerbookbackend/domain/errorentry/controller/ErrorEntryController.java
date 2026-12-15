package com.errerbook.errerbookbackend.domain.errorentry.controller;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

import com.errerbook.errerbookbackend.domain.card.dto.request.CardRequest;
import com.errerbook.errerbookbackend.domain.card.dto.response.CardCreateResponse;
import com.errerbook.errerbookbackend.domain.card.service.CardAddService;
import com.errerbook.errerbookbackend.domain.errorentry.dto.request.ErrorCreateRequest;
import com.errerbook.errerbookbackend.domain.errorentry.dto.response.ErrorCreateResponse;
import com.errerbook.errerbookbackend.domain.errorentry.dto.response.ErrorDetailResponse;
import com.errerbook.errerbookbackend.domain.errorentry.dto.response.ErrorListResponse;
import com.errerbook.errerbookbackend.domain.errorentry.service.ErrorCreateService;
import com.errerbook.errerbookbackend.domain.errorentry.service.ErrorEntryService;
import com.errerbook.errerbookbackend.global.security.LoginUser;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ErrorEntryController {

	private final ErrorEntryService errorEntryService;
	private final ErrorCreateService errorCreateService;
	private final CardAddService cardAddService;

	@GetMapping("/books/{bookId}/errors")
	public ErrorListResponse findPage(
		@PathVariable Long bookId,
		@RequestParam(required = false) String q,
		@RequestParam(required = false) String category,
		@RequestParam(required = false) String difficulty,
		@RequestParam(defaultValue = "popular") String sort,
		@RequestParam(defaultValue = "0") int page,
		@RequestParam(defaultValue = "12") int size
	) {
		return errorEntryService.findPage(bookId, q, category, difficulty, sort, page, size);
	}

	@GetMapping("/errors/{errorId}")
	public ErrorDetailResponse findDetail(@PathVariable Long errorId) {
		return errorEntryService.findDetail(errorId);
	}

	@PostMapping("/errors")
	@ResponseStatus(HttpStatus.CREATED)
	public ErrorCreateResponse create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody ErrorCreateRequest request) {
		return errorCreateService.create(LoginUser.id(jwt), request);
	}

	@PostMapping("/errors/{errorId}/cards")
	@ResponseStatus(HttpStatus.CREATED)
	public CardCreateResponse addCard(@PathVariable Long errorId, @AuthenticationPrincipal Jwt jwt,
			@Valid @RequestBody CardRequest request) {
		return cardAddService.add(errorId, LoginUser.id(jwt), request);
	}
}
