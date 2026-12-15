package com.errerbook.errerbookbackend.domain.errorentry;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.SimpleTransactionStatus;

import com.errerbook.errerbookbackend.domain.book.entity.Book;
import com.errerbook.errerbookbackend.domain.book.repository.BookRepository;
import com.errerbook.errerbookbackend.domain.card.dto.request.CardRequest;
import com.errerbook.errerbookbackend.domain.card.entity.Card;
import com.errerbook.errerbookbackend.domain.card.entity.RawType;
import com.errerbook.errerbookbackend.domain.card.service.CardWriter;
import com.errerbook.errerbookbackend.domain.card.service.RepresentativeCardService;
import com.errerbook.errerbookbackend.domain.category.entity.Category;
import com.errerbook.errerbookbackend.domain.category.repository.CategoryRepository;
import com.errerbook.errerbookbackend.domain.errorentry.dto.request.ErrorCreateRequest;
import com.errerbook.errerbookbackend.domain.errorentry.entity.Difficulty;
import com.errerbook.errerbookbackend.domain.errorentry.repository.ErrorEntryRepository;
import com.errerbook.errerbookbackend.domain.errorentry.service.ErrorCreateService;
import com.errerbook.errerbookbackend.domain.user.entity.User;
import com.errerbook.errerbookbackend.domain.user.repository.UserRepository;
import com.errerbook.errerbookbackend.global.exception.BusinessException;
import com.errerbook.errerbookbackend.global.exception.ErrorCode;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// 도감 번호가 동시 등록으로 겹치면 새 번호로 최대 3번 다시 시도한다.
class ErrorCreateRetryTests {

	private static final DataIntegrityViolationException NUMBER_CONFLICT =
		new DataIntegrityViolationException("Duplicate entry '1-5' for key 'error_entries.uq_entries_book_number'");

	private final BookRepository books = mock(BookRepository.class);
	private final CategoryRepository categories = mock(CategoryRepository.class);
	private final UserRepository users = mock(UserRepository.class);
	private final ErrorEntryRepository entries = mock(ErrorEntryRepository.class);
	private final CardWriter cardWriter = mock(CardWriter.class);
	private final PlatformTransactionManager transactionManager = mock(PlatformTransactionManager.class);

	private ErrorCreateService service;

	@BeforeEach
	void setUp() {
		Book book = mock(Book.class);
		when(book.getId()).thenReturn(1L);
		when(book.getCode()).thenReturn("TST");
		when(books.findById(1L)).thenReturn(Optional.of(book));
		when(categories.findByCode("RUNTIME")).thenReturn(Optional.of(mock(Category.class)));
		when(users.findById(9L)).thenReturn(Optional.of(mock(User.class)));
		Card card = mock(Card.class);
		when(card.getId()).thenReturn(70L);
		when(cardWriter.create(any(), any(), any())).thenReturn(card);
		when(transactionManager.getTransaction(any())).thenReturn(new SimpleTransactionStatus());

		service = new ErrorCreateService(books, categories, users, entries, cardWriter,
			mock(RepresentativeCardService.class), transactionManager);
	}

	@Test
	void retriesWithNextNumber() {
		when(entries.findMaxNumber(1L)).thenReturn(4, 5, 6);
		when(entries.saveAndFlush(any())).thenThrow(NUMBER_CONFLICT, NUMBER_CONFLICT).thenAnswer(call -> call.getArgument(0));

		assertThat(service.create(9L, request()).code()).isEqualTo("TST-007");
		verify(entries, times(3)).saveAndFlush(any());
	}

	@Test
	void givesUpAfterThreeAttempts() {
		when(entries.findMaxNumber(1L)).thenReturn(4);
		when(entries.saveAndFlush(any())).thenThrow(NUMBER_CONFLICT);

		assertThatThrownBy(() -> service.create(9L, request()))
			.isInstanceOfSatisfying(BusinessException.class,
				e -> assertThat(e.getErrorCode()).isEqualTo(ErrorCode.NUMBER_CONFLICT));
		verify(entries, times(3)).saveAndFlush(any());
	}

	private static ErrorCreateRequest request() {
		CardRequest card = new CardRequest("제목", RawType.RAW, "NullPointerException", null, null, null, null, null,
			null, null, null, null, null, null, null, null, null, null, null);
		return new ErrorCreateRequest(1L, "NPE", "RUNTIME", "NullPointerException", Difficulty.EASY, null, false, card);
	}
}
