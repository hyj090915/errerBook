package com.errerbook.errerbookbackend.domain.card.service;

import java.time.LocalDate;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

import com.errerbook.errerbookbackend.domain.card.dto.request.CardRequest;
import com.errerbook.errerbookbackend.domain.card.dto.response.CardDetailResponse;
import com.errerbook.errerbookbackend.domain.card.entity.Card;
import com.errerbook.errerbookbackend.domain.card.repository.CardEnvRepository;
import com.errerbook.errerbookbackend.domain.card.repository.CardImageRepository;
import com.errerbook.errerbookbackend.domain.card.repository.CardLinkRepository;
import com.errerbook.errerbookbackend.domain.card.repository.CardRepository;
import com.errerbook.errerbookbackend.domain.card.repository.CardStepRepository;
import com.errerbook.errerbookbackend.domain.card.repository.CardViewRepository;
import com.errerbook.errerbookbackend.domain.user.dto.response.AuthorResponse;
import com.errerbook.errerbookbackend.domain.vote.entity.Vote;
import com.errerbook.errerbookbackend.domain.vote.entity.VoteType;
import com.errerbook.errerbookbackend.domain.vote.repository.VoteRepository;
import com.errerbook.errerbookbackend.global.config.ImageUrlResolver;
import com.errerbook.errerbookbackend.global.exception.BusinessException;
import com.errerbook.errerbookbackend.global.exception.ErrorCode;

@Service
@RequiredArgsConstructor
public class CardService {

	private final CardRepository cardRepository;
	private final CardViewRepository cardViewRepository;
	private final CardEnvRepository cardEnvRepository;
	private final CardStepRepository cardStepRepository;
	private final CardLinkRepository cardLinkRepository;
	private final CardImageRepository cardImageRepository;
	private final VoteRepository voteRepository;
	private final RepresentativeCardService representativeCardService;
	private final ImageUrlResolver imageUrlResolver;

	// 카드 본문 조회. viewerId는 로그인 사용자(인증 전이라 지금은 항상 null), guestKey는 비로그인 쿠키
	@Transactional
	public CardDetailResponse findDetail(Long cardId, Long viewerId, UUID guestKey) {
		Long errorEntryId = cardRepository.findErrorEntryId(cardId)
			.orElseThrow(() -> new BusinessException(ErrorCode.CARD_NOT_FOUND));
		recordView(cardId, errorEntryId, viewerId, guestKey);

		Card card = cardRepository.findDetail(cardId)
			.orElseThrow(() -> new BusinessException(ErrorCode.CARD_NOT_FOUND));
		return toResponse(card, viewerId);
	}

	// 하루 1회만 기록하고, 기록에 성공했을 때만 조회수를 올린다. 조회 구간에 닿으면 점수와 대표 카드를 재계산
	private void recordView(Long cardId, Long errorEntryId, Long viewerId, UUID guestKey) {
		LocalDate today = LocalDate.now();
		int recorded = viewerId != null
			? cardViewRepository.insertUserView(cardId, viewerId, today)
			: cardViewRepository.insertGuestView(cardId, guestKey.toString(), today);
		if (recorded == 0) {
			return;
		}
		cardRepository.incrementViewCount(cardId);
		if (ViewThreshold.isReached(cardRepository.findViewCount(cardId))) {
			cardRepository.recalculateScore(cardId);
			representativeCardService.refresh(errorEntryId);
		}
	}

	private CardDetailResponse toResponse(Card card, Long viewerId) {
		Long cardId = card.getId();
		VoteType myVote = viewerId == null ? null
			: voteRepository.findByCardIdAndUserId(cardId, viewerId).map(Vote::getType).orElse(null);
		return new CardDetailResponse(
			cardId,
			card.getTitle(),
			card.getRawType(),
			card.getRawText(),
			card.getStackTrace(),
			card.getCodeLang(),
			card.getCodeFile(),
			card.getCode(),
			card.getRunCommand(),
			toHttp(card),
			card.getConfigFile(),
			card.getConfigContent(),
			card.getExpectedResult(),
			card.getActualResult(),
			card.getCause(),
			card.getSolution(),
			cardEnvRepository.findByCardIdOrderBySortOrderAsc(cardId).stream()
				.map(env -> new CardRequest.Env(env.getKind(), env.getName(), env.getVersion()))
				.toList(),
			cardStepRepository.findByCardIdOrderBySortOrderAsc(cardId).stream()
				.map(step -> step.getContent())
				.toList(),
			cardLinkRepository.findByCardIdOrderBySortOrderAsc(cardId).stream()
				.map(link -> link.getUrl())
				.toList(),
			cardImageRepository.findByCardIdOrderBySortOrderAsc(cardId).stream()
				.map(image -> imageUrlResolver.toUrl(image.getS3Key()))
				.toList(),
			new AuthorResponse(card.getUser().getId(), card.getUser().getNickname()),
			card.getCreatedAt(),
			card.getLikeCount(),
			card.getDislikeCount(),
			card.getViewCount(),
			card.isFolded(),
			myVote,
			viewerId != null && viewerId.equals(card.getUser().getId()));
	}

	// HTTP 값이 하나도 없으면 null
	private static CardRequest.Http toHttp(Card card) {
		if (card.getHttpMethod() == null && card.getHttpPath() == null && card.getHttpStatus() == null
			&& card.getHttpRequestBody() == null && card.getHttpResponseBody() == null) {
			return null;
		}
		return new CardRequest.Http(card.getHttpMethod(), card.getHttpPath(),
			card.getHttpStatus() == null ? null : card.getHttpStatus().intValue(),
			card.getHttpRequestBody(), card.getHttpResponseBody());
	}
}
