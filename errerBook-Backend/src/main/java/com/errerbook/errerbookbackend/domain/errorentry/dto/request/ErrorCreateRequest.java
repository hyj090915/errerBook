package com.errerbook.errerbookbackend.domain.errorentry.dto.request;

import java.math.BigDecimal;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import com.errerbook.errerbookbackend.domain.card.dto.request.CardRequest;
import com.errerbook.errerbookbackend.domain.errorentry.entity.Difficulty;

// POST /api/errors 새 오류와 첫 카드 등록 요청
public record ErrorCreateRequest(
		@NotNull(message = "도감을 골라 주세요.")
		Long bookId,

		@NotBlank(message = "오류 이름을 입력해 주세요.")
		@Size(max = 100, message = "오류 이름은 100자 이하로 입력해 주세요.")
		String name,

		@NotBlank(message = "카테고리를 골라 주세요.")
		String categoryCode,

		@Size(max = 150, message = "고정 값은 150자 이하로 입력해 주세요.")
		String fixedValue,

		@NotNull(message = "난이도를 골라 주세요.")
		Difficulty difficulty,

		// AI 분류 신뢰도. AI 실패면 null
		@DecimalMin(value = "0.00", message = "AI 신뢰도는 0~1 사이여야 합니다.")
		@DecimalMax(value = "1.00", message = "AI 신뢰도는 0~1 사이여야 합니다.")
		@Digits(integer = 1, fraction = 2, message = "AI 신뢰도는 소수 둘째 자리까지 보내 주세요.")
		BigDecimal aiConfidence,

		boolean aiEdited,

		@NotNull(message = "카드 내용을 보내 주세요.")
		@Valid
		CardRequest card
) {
}
