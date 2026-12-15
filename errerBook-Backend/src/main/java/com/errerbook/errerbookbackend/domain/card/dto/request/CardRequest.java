package com.errerbook.errerbookbackend.domain.card.dto.request;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import com.errerbook.errerbookbackend.domain.card.entity.EnvironmentKind;
import com.errerbook.errerbookbackend.domain.card.entity.HttpMethod;
import com.errerbook.errerbookbackend.domain.card.entity.RawType;

// 카드 입력 본문. POST /api/errors의 card, POST /api/errors/{errorId}/cards, PUT /api/cards/{cardId}, POST /api/register/classify
// 길이 제한은 DB 컬럼 길이와 같다. 긴 본문(TEXT)은 따로 제한하지 않는다.
public record CardRequest(
		@NotBlank(message = "카드 제목을 입력해 주세요.")
		@Size(max = 100, message = "카드 제목은 100자 이하로 입력해 주세요.")
		String title,

		@NotNull(message = "원문인지 증상인지 골라 주세요.")
		RawType rawType,

		@NotBlank(message = "오류 원문이나 증상을 입력해 주세요.")
		String rawText,

		String stackTrace,

		@Size(max = 20, message = "코드 언어는 20자 이하로 입력해 주세요.")
		String codeLang,

		@Size(max = 100, message = "코드 파일 이름은 100자 이하로 입력해 주세요.")
		String codeFile,

		String code,

		@Size(max = 255, message = "실행 명령어는 255자 이하로 입력해 주세요.")
		String runCommand,

		@Valid
		Http http,

		@Size(max = 50, message = "설정 파일 이름은 50자 이하로 입력해 주세요.")
		String configFile,

		String configContent,
		String expectedResult,
		String actualResult,
		String cause,
		String solution,

		@Size(max = 20, message = "실행 환경은 20개까지 넣을 수 있습니다.")
		List<@Valid @NotNull Env> envs,

		@Size(max = 30, message = "재현 단계는 30개까지 넣을 수 있습니다.")
		List<@NotBlank(message = "빈 재현 단계가 있습니다.")
			@Size(max = 255, message = "재현 단계는 한 줄에 255자 이하로 입력해 주세요.") String> steps,

		@Size(max = 10, message = "참고 링크는 10개까지 넣을 수 있습니다.")
		List<@NotBlank(message = "빈 링크가 있습니다.")
			@Size(max = 500, message = "링크는 500자 이하로 입력해 주세요.") String> links,

		@Size(max = 3, message = "이미지는 카드당 3장까지 올릴 수 있습니다.")
		List<@NotBlank(message = "빈 이미지 키가 있습니다.")
			@Size(max = 255, message = "이미지 키가 너무 깁니다.") String> imageKeys
) {

	// HTTP 요청, 응답 정보
	public record Http(
			HttpMethod method,

			@Size(max = 255, message = "요청 경로는 255자 이하로 입력해 주세요.")
			String path,

			@Min(value = 100, message = "응답 상태 코드는 100~599 사이여야 합니다.")
			@Max(value = 599, message = "응답 상태 코드는 100~599 사이여야 합니다.")
			Integer status,

			String requestBody,
			String responseBody
	) {
	}

	// 실행 환경 칩 한 개
	public record Env(
			@NotNull(message = "실행 환경 종류를 골라 주세요.")
			EnvironmentKind kind,

			@NotBlank(message = "실행 환경 이름을 입력해 주세요.")
			@Size(max = 50, message = "실행 환경 이름은 50자 이하로 입력해 주세요.")
			String name,

			@Size(max = 30, message = "버전은 30자 이하로 입력해 주세요.")
			String version
	) {
	}
}
