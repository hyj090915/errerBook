package com.errerbook.errerbookbackend.domain.vote.service;

import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

import com.errerbook.errerbookbackend.domain.card.entity.Card;
import com.errerbook.errerbookbackend.domain.card.repository.CardRepository;
import com.errerbook.errerbookbackend.domain.card.service.RepresentativeCardService;
import com.errerbook.errerbookbackend.domain.user.repository.UserRepository;
import com.errerbook.errerbookbackend.domain.vote.dto.response.VoteResponse;
import com.errerbook.errerbookbackend.domain.vote.entity.Vote;
import com.errerbook.errerbookbackend.domain.vote.entity.VoteType;
import com.errerbook.errerbookbackend.domain.vote.repository.VoteRepository;
import com.errerbook.errerbookbackend.global.exception.BusinessException;
import com.errerbook.errerbookbackend.global.exception.ErrorCode;

// 투표는 1인 1표. 수가 바뀌면 점수를 바로 다시 계산하고 대표 카드도 갱신한다.
@Service
@RequiredArgsConstructor
@Transactional
public class VoteService {

	private final CardRepository cardRepository;
	private final VoteRepository voteRepository;
	private final UserRepository userRepository;
	private final RepresentativeCardService representativeCardService;

	// 없으면 생성, 있으면 변경. 같은 값이면 그대로 둔다
	public VoteResponse vote(Long cardId, Long userId, VoteType type) {
		Card card = findCard(cardId);
		if (card.getUser().getId().equals(userId)) {
			throw new BusinessException(ErrorCode.SELF_VOTE);
		}

		Optional<Vote> existing = voteRepository.findByCardIdAndUserId(cardId, userId);
		if (existing.isEmpty()) {
			voteRepository.saveAndFlush(new Vote(card, userRepository.getReferenceById(userId), type));
			applyCounts(card, delta(type, VoteType.LIKE), delta(type, VoteType.DISLIKE));
		} else if (existing.get().getType() != type) {
			VoteType before = existing.get().getType();
			existing.get().setType(type);
			voteRepository.flush();
			applyCounts(card,
				delta(type, VoteType.LIKE) - delta(before, VoteType.LIKE),
				delta(type, VoteType.DISLIKE) - delta(before, VoteType.DISLIKE));
		}
		return response(cardId, type);
	}

	// 투표가 없으면 아무것도 바꾸지 않고 현재 수만 돌려준다
	public VoteResponse cancel(Long cardId, Long userId) {
		Card card = findCard(cardId);
		voteRepository.findByCardIdAndUserId(cardId, userId).ifPresent(vote -> {
			VoteType before = vote.getType();
			voteRepository.delete(vote);
			voteRepository.flush();
			applyCounts(card, -delta(before, VoteType.LIKE), -delta(before, VoteType.DISLIKE));
		});
		return response(cardId, null);
	}

	private Card findCard(Long cardId) {
		return cardRepository.findById(cardId)
			.orElseThrow(() -> new BusinessException(ErrorCode.CARD_NOT_FOUND));
	}

	// 투표 행을 먼저 저장한 뒤 수와 점수를 SQL로 바꾼다. 이 UPDATE들은 영속성 컨텍스트를 비운다
	private void applyCounts(Card card, int likeDelta, int dislikeDelta) {
		Long errorEntryId = card.getErrorEntry().getId();
		cardRepository.adjustVoteCounts(card.getId(), likeDelta, dislikeDelta);
		cardRepository.recalculateScore(card.getId());
		representativeCardService.refresh(errorEntryId);
	}

	private VoteResponse response(Long cardId, VoteType myVote) {
		Card card = findCard(cardId);
		return new VoteResponse(card.getLikeCount(), card.getDislikeCount(), myVote);
	}

	private static int delta(VoteType type, VoteType target) {
		return type == target ? 1 : 0;
	}
}
