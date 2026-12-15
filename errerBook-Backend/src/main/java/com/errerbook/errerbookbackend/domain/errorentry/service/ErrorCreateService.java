package com.errerbook.errerbookbackend.domain.errorentry.service;

import org.springframework.core.NestedExceptionUtils;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import com.errerbook.errerbookbackend.domain.book.entity.Book;
import com.errerbook.errerbookbackend.domain.book.repository.BookRepository;
import com.errerbook.errerbookbackend.domain.card.entity.Card;
import com.errerbook.errerbookbackend.domain.card.service.CardWriter;
import com.errerbook.errerbookbackend.domain.card.service.RepresentativeCardService;
import com.errerbook.errerbookbackend.domain.category.entity.Category;
import com.errerbook.errerbookbackend.domain.category.repository.CategoryRepository;
import com.errerbook.errerbookbackend.domain.errorentry.dto.request.ErrorCreateRequest;
import com.errerbook.errerbookbackend.domain.errorentry.dto.response.ErrorCreateResponse;
import com.errerbook.errerbookbackend.domain.errorentry.entity.ErrorEntry;
import com.errerbook.errerbookbackend.domain.errorentry.repository.ErrorEntryRepository;
import com.errerbook.errerbookbackend.domain.user.entity.User;
import com.errerbook.errerbookbackend.domain.user.repository.UserRepository;
import com.errerbook.errerbookbackend.global.exception.BusinessException;
import com.errerbook.errerbookbackend.global.exception.ErrorCode;

// 새 오류와 첫 카드 등록.
// 도감 번호는 같은 책의 MAX(number) + 1. 동시에 등록해서 번호가 겹치면 UQ(book_id, number)에 걸리므로
// 시도마다 새 트랜잭션으로 다시 계산해서 최대 3번까지 저장한다.
@Service
public class ErrorCreateService {

	static final int MAX_ATTEMPTS = 3;
	private static final String NUMBER_UNIQUE_KEY = "uq_entries_book_number";
	private static final String IMAGE_KEY_UNIQUE_KEY = "uq_card_images_s3_key";

	private final BookRepository bookRepository;
	private final CategoryRepository categoryRepository;
	private final UserRepository userRepository;
	private final ErrorEntryRepository errorEntryRepository;
	private final CardWriter cardWriter;
	private final RepresentativeCardService representativeCardService;
	private final TransactionTemplate transaction;

	public ErrorCreateService(BookRepository bookRepository, CategoryRepository categoryRepository,
			UserRepository userRepository, ErrorEntryRepository errorEntryRepository, CardWriter cardWriter,
			RepresentativeCardService representativeCardService, PlatformTransactionManager transactionManager) {
		this.bookRepository = bookRepository;
		this.categoryRepository = categoryRepository;
		this.userRepository = userRepository;
		this.errorEntryRepository = errorEntryRepository;
		this.cardWriter = cardWriter;
		this.representativeCardService = representativeCardService;
		this.transaction = new TransactionTemplate(transactionManager);
	}

	public ErrorCreateResponse create(Long userId, ErrorCreateRequest request) {
		CardWriter.validate(request.card());
		for (int attempt = 1; ; attempt++) {
			try {
				return transaction.execute(status -> createOnce(userId, request));
			} catch (DataIntegrityViolationException e) {
				String reason = String.valueOf(NestedExceptionUtils.getMostSpecificCause(e).getMessage());
				if (reason.contains(IMAGE_KEY_UNIQUE_KEY)) {
					throw new BusinessException(ErrorCode.INVALID_INPUT, "이미 다른 카드에 쓰인 이미지입니다.");
				}
				if (!reason.contains(NUMBER_UNIQUE_KEY)) {
					throw e;
				}
				if (attempt == MAX_ATTEMPTS) {
					throw new BusinessException(ErrorCode.NUMBER_CONFLICT);
				}
			}
		}
	}

	private ErrorCreateResponse createOnce(Long userId, ErrorCreateRequest request) {
		Book book = bookRepository.findById(request.bookId())
			.orElseThrow(() -> new BusinessException(ErrorCode.BOOK_NOT_FOUND));
		Category category = categoryRepository.findByCode(request.categoryCode().strip())
			.orElseThrow(() -> new BusinessException(ErrorCode.CATEGORY_NOT_FOUND));
		// 토큰은 맞는데 사용자가 없으면 다시 로그인하게 한다
		User user = userRepository.findById(userId)
			.orElseThrow(() -> new BusinessException(ErrorCode.INVALID_TOKEN));

		String fixedValue = request.fixedValue() == null || request.fixedValue().isBlank()
			? null : request.fixedValue().strip();
		int number = errorEntryRepository.findMaxNumber(book.getId()) + 1;
		ErrorEntry entry = new ErrorEntry(book, number, request.name().strip(), category, request.difficulty(),
			Snapshot.of(request.card().rawText(), fixedValue), request.card().rawType(), user);
		entry.setFixedValue(fixedValue);
		entry.setAiConfidence(request.aiConfidence());
		entry.setAiEdited(request.aiEdited());
		// 번호 충돌을 이 시도 안에서 바로 알 수 있게 즉시 INSERT
		errorEntryRepository.saveAndFlush(entry);

		Card card = cardWriter.create(entry, user, request.card());
		representativeCardService.refresh(entry.getId());
		errorEntryRepository.flush();

		return new ErrorCreateResponse(entry.getId(), book.getCode() + "-" + String.format("%03d", number), card.getId());
	}
}
