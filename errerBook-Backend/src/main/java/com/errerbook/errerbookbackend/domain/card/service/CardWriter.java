package com.errerbook.errerbookbackend.domain.card.service;

import java.util.HashSet;
import java.util.List;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;

import com.errerbook.errerbookbackend.domain.card.dto.request.CardRequest;
import com.errerbook.errerbookbackend.domain.card.entity.Card;
import com.errerbook.errerbookbackend.domain.card.entity.CardEnv;
import com.errerbook.errerbookbackend.domain.card.entity.CardImage;
import com.errerbook.errerbookbackend.domain.card.entity.CardLink;
import com.errerbook.errerbookbackend.domain.card.entity.CardStep;
import com.errerbook.errerbookbackend.domain.card.repository.CardEnvRepository;
import com.errerbook.errerbookbackend.domain.card.repository.CardImageRepository;
import com.errerbook.errerbookbackend.domain.card.repository.CardLinkRepository;
import com.errerbook.errerbookbackend.domain.card.repository.CardRepository;
import com.errerbook.errerbookbackend.domain.card.repository.CardStepRepository;
import com.errerbook.errerbookbackend.domain.errorentry.entity.ErrorEntry;
import com.errerbook.errerbookbackend.domain.user.entity.User;
import com.errerbook.errerbookbackend.global.exception.BusinessException;
import com.errerbook.errerbookbackend.global.exception.ErrorCode;

// 카드 본문과 환경, 재현 단계, 링크, 이미지를 함께 저장한다. 새 오류 등록과 카드 추가가 같이 쓴다.
// 호출하는 쪽 트랜잭션 안에서 실행된다. 순서 번호(sort_order)는 1부터 매긴다.
@Component
@RequiredArgsConstructor
public class CardWriter {

	private final CardRepository cardRepository;
	private final CardEnvRepository cardEnvRepository;
	private final CardStepRepository cardStepRepository;
	private final CardLinkRepository cardLinkRepository;
	private final CardImageRepository cardImageRepository;

	// 무엇이든 저장하기 전에 부른다. 어노테이션으로 못 거르는 규칙만 본다
	public static void validate(CardRequest request) {
		List<String> imageKeys = orEmpty(request.imageKeys());
		if (new HashSet<>(imageKeys).size() != imageKeys.size()) {
			throw new BusinessException(ErrorCode.INVALID_INPUT, "같은 이미지를 두 번 넣을 수 없습니다.");
		}
	}

	public Card create(ErrorEntry errorEntry, User author, CardRequest request) {
		validate(request);
		List<String> imageKeys = orEmpty(request.imageKeys());

		Card card = new Card(errorEntry, author, request.title().strip(), request.rawType(), request.rawText());
		card.setStackTrace(blankToNull(request.stackTrace()));
		card.setCodeLang(blankToNull(request.codeLang()));
		card.setCodeFile(blankToNull(request.codeFile()));
		card.setCode(blankToNull(request.code()));
		card.setRunCommand(blankToNull(request.runCommand()));
		CardRequest.Http http = request.http();
		if (http != null) {
			card.setHttpMethod(http.method());
			card.setHttpPath(blankToNull(http.path()));
			card.setHttpStatus(http.status() == null ? null : http.status().shortValue());
			card.setHttpRequestBody(blankToNull(http.requestBody()));
			card.setHttpResponseBody(blankToNull(http.responseBody()));
		}
		card.setConfigFile(blankToNull(request.configFile()));
		card.setConfigContent(blankToNull(request.configContent()));
		card.setExpectedResult(blankToNull(request.expectedResult()));
		card.setActualResult(blankToNull(request.actualResult()));
		card.setCause(blankToNull(request.cause()));
		card.setSolution(blankToNull(request.solution()));
		cardRepository.save(card);

		List<CardRequest.Env> envs = orEmpty(request.envs());
		for (int i = 0; i < envs.size(); i++) {
			CardRequest.Env env = envs.get(i);
			cardEnvRepository.save(new CardEnv(card, env.kind(), env.name().strip(), blankToNull(env.version()), i + 1));
		}
		List<String> steps = orEmpty(request.steps());
		for (int i = 0; i < steps.size(); i++) {
			cardStepRepository.save(new CardStep(card, i + 1, steps.get(i).strip()));
		}
		List<String> links = orEmpty(request.links());
		for (int i = 0; i < links.size(); i++) {
			cardLinkRepository.save(new CardLink(card, i + 1, links.get(i).strip()));
		}
		for (int i = 0; i < imageKeys.size(); i++) {
			cardImageRepository.save(new CardImage(card, i + 1, imageKeys.get(i)));
		}
		return card;
	}

	private static <T> List<T> orEmpty(List<T> values) {
		return values == null ? List.of() : values;
	}

	private static String blankToNull(String value) {
		return value == null || value.isBlank() ? null : value;
	}
}
