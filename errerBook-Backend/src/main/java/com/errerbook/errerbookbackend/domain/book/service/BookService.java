package com.errerbook.errerbookbackend.domain.book.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

import com.errerbook.errerbookbackend.domain.book.dto.response.BookDetailResponse;
import com.errerbook.errerbookbackend.domain.book.dto.response.BookListItemResponse;
import com.errerbook.errerbookbackend.domain.book.repository.BookRepository;
import com.errerbook.errerbookbackend.global.common.PageInfo;
import com.errerbook.errerbookbackend.global.common.PageResponse;
import com.errerbook.errerbookbackend.global.exception.BusinessException;
import com.errerbook.errerbookbackend.global.exception.ErrorCode;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BookService {

	private static final int MAX_PAGE_SIZE = 100;

	private final BookRepository bookRepository;

	public PageResponse<BookListItemResponse> findPage(String q, String sort, int page, int size) {
		if (page < 0 || size < 1 || size > MAX_PAGE_SIZE) {
			throw new BusinessException(ErrorCode.INVALID_INPUT, "page는 0 이상, size는 1~100 사이여야 합니다.");
		}
		String keyword = (q == null || q.isBlank()) ? null : q.strip();
		Page<BookListItemResponse> result = bookRepository.findPage(
			keyword, BookSort.from(sort).name(), PageRequest.of(page, size));
		return new PageResponse<>(result.getContent(),
			new PageInfo(result.getNumber(), result.getSize(), result.getTotalElements(), result.getTotalPages()));
	}

	public BookDetailResponse findDetail(Long bookId) {
		return bookRepository.findDetail(bookId)
			.orElseThrow(() -> new BusinessException(ErrorCode.BOOK_NOT_FOUND));
	}
}
