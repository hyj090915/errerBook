package com.errerbook.errerbookbackend.domain.errorentry.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

import com.errerbook.errerbookbackend.domain.errorentry.dto.response.ErrorDetailResponse;
import com.errerbook.errerbookbackend.domain.errorentry.dto.response.ErrorListResponse;
import com.errerbook.errerbookbackend.domain.errorentry.service.ErrorEntryService;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ErrorEntryController {

	private final ErrorEntryService errorEntryService;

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
}
