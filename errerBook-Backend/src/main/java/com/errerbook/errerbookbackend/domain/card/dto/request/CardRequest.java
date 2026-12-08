package com.errerbook.errerbookbackend.domain.card.dto.request;

import java.util.List;

import com.errerbook.errerbookbackend.domain.card.entity.EnvironmentKind;
import com.errerbook.errerbookbackend.domain.card.entity.HttpMethod;
import com.errerbook.errerbookbackend.domain.card.entity.RawType;

// 카드 입력 본문. POST /api/errors의 card, POST /api/errors/{errorId}/cards, PUT /api/cards/{cardId}, POST /api/register/classify
public record CardRequest(
		String title,
		RawType rawType,
		String rawText,
		String stackTrace,
		String codeLang,
		String codeFile,
		String code,
		String runCommand,
		Http http,
		String configFile,
		String configContent,
		String expectedResult,
		String actualResult,
		String cause,
		String solution,
		List<Env> envs,
		List<String> steps,
		List<String> links,
		List<String> imageKeys
) {

	// HTTP 요청, 응답 정보
	public record Http(
			HttpMethod method,
			String path,
			Integer status,
			String requestBody,
			String responseBody
	) {
	}

	// 실행 환경 칩 한 개
	public record Env(
			EnvironmentKind kind,
			String name,
			String version
	) {
	}
}
