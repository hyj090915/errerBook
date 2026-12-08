package com.errerbook.errerbookbackend.domain.card.dto.response;

import java.time.LocalDateTime;
import java.util.List;

import com.errerbook.errerbookbackend.domain.card.entity.RawType;
import com.errerbook.errerbookbackend.domain.user.dto.response.AuthorResponse;
import com.errerbook.errerbookbackend.domain.vote.entity.VoteType;
import com.errerbook.errerbookbackend.domain.card.dto.request.CardRequest;

// GET /api/cards/{cardId} 카드 본문 전체
public record CardDetailResponse(
		Long cardId,
		String title,
		RawType rawType,
		String rawText,
		String stackTrace,
		String codeLang,
		String codeFile,
		String code,
		String runCommand,
		CardRequest.Http http,
		String configFile,
		String configContent,
		String expectedResult,
		String actualResult,
		String cause,
		String solution,
		List<CardRequest.Env> envs,
		List<String> steps,
		List<String> links,
		List<String> imageUrls,
		AuthorResponse author,
		LocalDateTime createdAt,
		int likeCount,
		int dislikeCount,
		int viewCount,
		boolean folded,
		VoteType myVote,
		boolean isMine
) {
}
