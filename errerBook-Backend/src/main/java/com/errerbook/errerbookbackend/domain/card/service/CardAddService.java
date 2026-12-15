package com.errerbook.errerbookbackend.domain.card.service;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

import com.errerbook.errerbookbackend.domain.card.dto.request.CardRequest;
import com.errerbook.errerbookbackend.domain.card.dto.response.CardCreateResponse;
import com.errerbook.errerbookbackend.domain.card.entity.Card;
import com.errerbook.errerbookbackend.domain.errorentry.entity.ErrorEntry;
import com.errerbook.errerbookbackend.domain.errorentry.repository.ErrorEntryRepository;
import com.errerbook.errerbookbackend.domain.user.entity.User;
import com.errerbook.errerbookbackend.domain.user.repository.UserRepository;
import com.errerbook.errerbookbackend.global.exception.BusinessException;
import com.errerbook.errerbookbackend.global.exception.ErrorCode;

// 기존 오류에 카드 추가. 상세 화면의 "내 정리 추가"도 여기로 온다
@Service
@RequiredArgsConstructor
public class CardAddService {

	private final ErrorEntryRepository errorEntryRepository;
	private final UserRepository userRepository;
	private final CardWriter cardWriter;
	private final RepresentativeCardService representativeCardService;

	@Transactional
	public CardCreateResponse add(Long errorId, Long userId, CardRequest request) {
		CardWriter.validate(request);
		ErrorEntry entry = errorEntryRepository.findById(errorId)
			.filter(found -> found.getDeletedAt() == null)
			.orElseThrow(() -> new BusinessException(ErrorCode.ERROR_NOT_FOUND));
		// 토큰은 맞는데 사용자가 없으면 다시 로그인하게 한다
		User user = userRepository.findById(userId)
			.orElseThrow(() -> new BusinessException(ErrorCode.INVALID_TOKEN));

		Card card = cardWriter.create(entry, user, request);
		try {
			errorEntryRepository.flush();
		} catch (DataIntegrityViolationException e) {
			// 이미지 키는 전체에서 한 번만 쓸 수 있다 (UQ s3_key)
			throw new BusinessException(ErrorCode.INVALID_INPUT, "이미 다른 카드에 쓰인 이미지입니다.");
		}
		representativeCardService.refresh(entry.getId());
		return new CardCreateResponse(card.getId());
	}
}
