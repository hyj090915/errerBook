package com.errerbook.errerbookbackend.domain.errorentry.service;

import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

import com.errerbook.errerbookbackend.domain.book.repository.BookRepository;
import com.errerbook.errerbookbackend.domain.errorentry.dto.response.ErrorListItemResponse;
import com.errerbook.errerbookbackend.domain.errorentry.dto.response.ErrorListResponse;
import com.errerbook.errerbookbackend.domain.errorentry.entity.Difficulty;
import com.errerbook.errerbookbackend.domain.errorentry.repository.ErrorEntrySearchRepository;
import com.errerbook.errerbookbackend.domain.errorentry.repository.ErrorEntrySearchRepository.Counts;
import com.errerbook.errerbookbackend.domain.errorentry.repository.ErrorEntrySearchRepository.Filter;
import com.errerbook.errerbookbackend.global.common.PageInfo;
import com.errerbook.errerbookbackend.global.exception.BusinessException;
import com.errerbook.errerbookbackend.global.exception.ErrorCode;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ErrorEntryService {

	private static final int MAX_PAGE_SIZE = 100;

	private final BookRepository bookRepository;
	private final ErrorEntrySearchRepository searchRepository;

	public ErrorListResponse findPage(Long bookId, String q, String category, String difficulty,
			String sort, int page, int size) {
		if (page < 0 || size < 1 || size > MAX_PAGE_SIZE) {
			throw new BusinessException(ErrorCode.INVALID_INPUT, "page는 0 이상, size는 1~100 사이여야 합니다.");
		}
		ErrorSort errorSort = ErrorSort.from(sort);
		if (!bookRepository.existsById(bookId)) {
			throw new BusinessException(ErrorCode.BOOK_NOT_FOUND);
		}

		String keyword = blankToNull(q);
		SearchQuery search = keyword == null ? null : SearchQuery.parse(keyword);
		Filter filter = new Filter(bookId, blankToNull(category), parseDifficulty(difficulty), keyword, search);

		Counts counts = searchRepository.count(filter);
		List<ErrorListItemResponse> content = searchRepository.findPage(filter, errorSort, page * size, size);
		int totalPages = (int) ((counts.total() + size - 1) / size);
		return new ErrorListResponse(
			content,
			search == null ? null : search.fixedValue(),
			counts.fixedMatch(),
			search == null ? 0 : counts.total() - counts.fixedMatch(),
			new PageInfo(page, size, counts.total(), totalPages));
	}

	private Difficulty parseDifficulty(String value) {
		String difficulty = blankToNull(value);
		if (difficulty == null) {
			return null;
		}
		try {
			return Difficulty.valueOf(difficulty.toUpperCase(Locale.ROOT));
		} catch (IllegalArgumentException e) {
			throw new BusinessException(ErrorCode.INVALID_INPUT, "difficulty는 BEGINNER, EASY, MEDIUM, HARD 중 하나여야 합니다.");
		}
	}

	private static String blankToNull(String value) {
		return value == null || value.isBlank() ? null : value.strip();
	}
}
