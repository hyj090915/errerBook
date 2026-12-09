package com.errerbook.errerbookbackend.domain.card.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

import com.errerbook.errerbookbackend.domain.card.repository.CardRepository;
import com.errerbook.errerbookbackend.domain.errorentry.repository.ErrorEntryRepository;

// 대표 카드 갱신. 오류 안에서 점수 1등 카드와 그 점수를 저장하고, 카드가 없으면 둘 다 null
// 카드 생성, 투표, 카드 삭제, 조회 구간 돌파 때 호출한다.
@Service
@RequiredArgsConstructor
public class RepresentativeCardService {

	private final CardRepository cardRepository;
	private final ErrorEntryRepository errorEntryRepository;

	@Transactional
	public void refresh(Long errorEntryId) {
		errorEntryRepository.findById(errorEntryId).ifPresent(entry ->
			entry.assignRepresentativeCard(
				cardRepository.findFirstByErrorEntryIdOrderByScoreDescIdAsc(errorEntryId).orElse(null)));
	}
}
