package com.errerbook.errerbookbackend.domain.book.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

import com.errerbook.errerbookbackend.domain.book.dto.response.BookDetailResponse;
import com.errerbook.errerbookbackend.domain.book.dto.response.BookListItemResponse;
import com.errerbook.errerbookbackend.domain.book.service.BookService;
import com.errerbook.errerbookbackend.global.common.PageResponse;

@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
public class BookController {

	private final BookService bookService;

	@GetMapping
	public PageResponse<BookListItemResponse> findPage(
		@RequestParam(required = false) String q,
		@RequestParam(defaultValue = "errors") String sort,
		@RequestParam(defaultValue = "0") int page,
		@RequestParam(defaultValue = "12") int size
	) {
		return bookService.findPage(q, sort, page, size);
	}

	@GetMapping("/{bookId}")
	public BookDetailResponse findDetail(@PathVariable Long bookId) {
		return bookService.findDetail(bookId);
	}
}
