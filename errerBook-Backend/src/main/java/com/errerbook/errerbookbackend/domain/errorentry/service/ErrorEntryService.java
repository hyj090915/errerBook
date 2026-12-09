package com.errerbook.errerbookbackend.domain.errorentry.service;

import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

import com.errerbook.errerbookbackend.domain.book.repository.BookRepository;
import com.errerbook.errerbookbackend.domain.card.entity.Card;
import com.errerbook.errerbookbackend.domain.card.repository.CardRepository;
import com.errerbook.errerbookbackend.domain.category.dto.response.CategoryResponse;
import com.errerbook.errerbookbackend.domain.category.entity.Category;
import com.errerbook.errerbookbackend.domain.errorentry.dto.response.ErrorDetailResponse;
import com.errerbook.errerbookbackend.domain.errorentry.dto.response.ErrorDetailResponse.BookInfo;
import com.errerbook.errerbookbackend.domain.errorentry.dto.response.ErrorDetailResponse.CardSummary;
import com.errerbook.errerbookbackend.domain.errorentry.dto.response.ErrorDetailResponse.ErrorInfo;
import com.errerbook.errerbookbackend.domain.errorentry.dto.response.ErrorDetailResponse.SimilarError;
import com.errerbook.errerbookbackend.domain.errorentry.dto.response.ErrorListItemResponse;
import com.errerbook.errerbookbackend.domain.errorentry.dto.response.ErrorListResponse;
import com.errerbook.errerbookbackend.domain.errorentry.entity.Difficulty;
import com.errerbook.errerbookbackend.domain.errorentry.entity.ErrorEntry;
import com.errerbook.errerbookbackend.domain.errorentry.repository.ErrorEntryRepository;
import com.errerbook.errerbookbackend.domain.errorentry.repository.ErrorEntrySearchRepository;
import com.errerbook.errerbookbackend.domain.errorentry.repository.ErrorEntrySearchRepository.Filter;
import com.errerbook.errerbookbackend.domain.errorentry.repository.ErrorEntrySearchRepository.Result;
import com.errerbook.errerbookbackend.global.common.PageInfo;
import com.errerbook.errerbookbackend.global.exception.BusinessException;
import com.errerbook.errerbookbackend.global.exception.ErrorCode;
import com.errerbook.errerbookbackend.domain.user.dto.response.AuthorResponse;
import com.errerbook.errerbookbackend.domain.user.entity.User;
import com.errerbook.errerbookbackend.global.util.TextSummary;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ErrorEntryService {

	private static final int MAX_PAGE_SIZE = 100;
	private static final int SIMILAR_LIMIT = 3;

	private final BookRepository bookRepository;
	private final ErrorEntrySearchRepository searchRepository;
	private final ErrorEntryRepository errorEntryRepository;
	private final CardRepository cardRepository;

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

		// 검색어가 있으면 검색 순서로 고정하고 sort는 무시한다
		Result result = search == null
			? searchRepository.findPage(filter, errorSort, page * size, size)
			: searchRepository.search(filter, page * size, size);
		int totalPages = (int) ((result.total() + size - 1) / size);
		return new ErrorListResponse(
			result.content(),
			search == null ? null : search.fixedValue(),
			result.fixedMatch(),
			search == null ? 0 : result.total() - result.fixedMatch(),
			new PageInfo(page, size, result.total(), totalPages));
	}

	public ErrorDetailResponse findDetail(Long errorId) {
		ErrorEntry entry = errorEntryRepository.findDetail(errorId)
			.orElseThrow(() -> new BusinessException(ErrorCode.ERROR_NOT_FOUND));
		List<Card> cards = cardRepository.findDeck(errorId);
		String code = entry.getBook().getCode() + "-" + String.format("%03d", entry.getNumber());

		Long representativeCardId = cards.isEmpty() || entry.getRepresentativeCard() == null
			? null : entry.getRepresentativeCard().getId();
		ErrorListItemResponse.Representative rep = cards.stream()
			.filter(card -> card.getId().equals(representativeCardId))
			.findFirst()
			.map(card -> new ErrorListItemResponse.Representative(card.getLikeCount(), card.getViewCount(),
				TextSummary.summarize(card.getCause())))
			.orElse(null);
		ErrorInfo error = new ErrorInfo(entry.getId(), code, entry.getName(), toResponse(entry.getCategory()),
			entry.getDifficulty(), entry.getFixedValue(), entry.getSnapshot(), entry.getSnapshotType(),
			toAuthor(entry.getFirstFinder()), cards.size(), rep, entry.getCreatedAt());
		BookInfo book = new BookInfo(entry.getBook().getId(), entry.getBook().getName(), entry.getBook().getCode());
		List<CardSummary> summaries = cards.stream()
			.map(card -> new CardSummary(card.getId(), card.getTitle(), toAuthor(card.getUser()), card.getLikeCount(),
				TextSummary.summarize(card.getCause()), TextSummary.summarize(card.getSolution()), card.isFolded()))
			.toList();
		return new ErrorDetailResponse(error, book, representativeCardId, summaries, findSimilar(entry));
	}

	private List<SimilarError> findSimilar(ErrorEntry entry) {
		String text = entry.getFixedValue() == null ? entry.getName() : entry.getName() + " " + entry.getFixedValue();
		return searchRepository.findSimilar(entry.getBook().getId(), text, entry.getCategory().getId(),
			entry.getId(), SIMILAR_LIMIT);
	}

	private static CategoryResponse toResponse(Category category) {
		return new CategoryResponse(category.getCode(), category.getName(), category.getColorHex(),
			category.getTintHex());
	}

	private static AuthorResponse toAuthor(User user) {
		return new AuthorResponse(user.getId(), user.getNickname());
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
