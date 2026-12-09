package com.errerbook.errerbookbackend.domain.errorentry.service;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// 오류 검색어 정리 결과. fixedValue는 고정 값 일치 비교용, fulltext는 FULLTEXT BOOLEAN MODE 검색용
public record SearchQuery(String fixedValue, String fulltext) {

	// FULLTEXT ngram 토큰 최소 길이
	private static final int MIN_FULLTEXT_LENGTH = 2;

	// 지울 값: UUID, 날짜와 시간, 경로, 파일 줄 번호, ID
	private static final List<Pattern> NOISE = List.of(
		Pattern.compile("\\b[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}\\b"),
		Pattern.compile("\\d{4}-\\d{2}-\\d{2}(?:[T ]\\d{2}:\\d{2}(?::\\d{2}(?:\\.\\d+)?)?(?:Z|[+-]\\d{2}:?\\d{2})?)?"),
		Pattern.compile("\\b\\d{1,2}:\\d{2}:\\d{2}(?:\\.\\d+)?\\b"),
		Pattern.compile("(?:[A-Za-z]:)?(?:[\\\\/][\\w.@-]+){2,}[\\\\/]?"),
		Pattern.compile("(?<=\\.(?:java|kt|js|jsx|ts|tsx|py|go|rb|c|cpp|cs)):\\d+(?::\\d+)?"),
		Pattern.compile("(?i)\\bline\\s+\\d+"),
		Pattern.compile("#\\d+"),
		Pattern.compile("\\b0x[0-9a-fA-F]+\\b"),
		Pattern.compile("\\b\\d{6,}\\b")
	);

	// BOOLEAN MODE 연산자. 검색어에 섞여 있으면 의미가 바뀌어서 공백으로 바꾼다
	private static final Pattern BOOLEAN_OPERATORS = Pattern.compile("[+\\-<>()~*\"@]");

	// 오류 원문에 흔한 영어 단어. 어디에나 있어서 검색 점수만 흐리므로 FULLTEXT에서 뺀다
	private static final Set<String> STOPWORDS = Set.of(
		"a", "an", "and", "are", "as", "at", "be", "been", "but", "by", "can", "cannot", "could", "did", "do",
		"does", "for", "from", "has", "have", "if", "in", "into", "is", "it", "its", "no", "not", "of", "on",
		"or", "so", "such", "that", "the", "then", "there", "these", "this", "to", "was", "were", "will",
		"with", "would");

	private static final Pattern EXCEPTION_CLASS =
		Pattern.compile("\\b(?:[a-z_$][\\w$]*\\.)*([A-Z][\\w$]*(?:Exception|Error))\\b");
	private static final Pattern ERROR_CODE =
		Pattern.compile("\\b(ERR_[A-Z0-9_]+|E(?:CONNREFUSED|CONNRESET|ADDRINUSE|NOENT|ACCES|PERM|TIMEDOUT)|\\d{4,5})\\b");
	private static final Pattern HTTP_STATUS = Pattern.compile(
		"(?i)(?:\\bHTTP(?:/\\d(?:\\.\\d)?)?\\s*|\\bstatus(?:\\s*code)?\\s*[:=]?\\s*)([1-5]\\d{2})\\b"
			+ "|\\b([1-5]\\d{2})\\s+(?:Not Found|Bad Request|Unauthorized|Forbidden|Method Not Allowed|Conflict"
			+ "|Internal Server Error|Bad Gateway|Service Unavailable|Gateway Timeout|Too Many Requests)");

	public static SearchQuery parse(String q) {
		String cleaned = q;
		for (Pattern noise : NOISE) {
			cleaned = noise.matcher(cleaned).replaceAll(" ");
		}
		cleaned = cleaned.replaceAll("\\s+", " ").strip();

		return new SearchQuery(extractFixedValue(cleaned), toFulltext(cleaned));
	}

	// FULLTEXT용 텍스트. 연산자, 흔한 영어 단어, ngram 최소 길이보다 짧은 단어를 빼고 남는 게 없으면 null
	public static String toFulltext(String text) {
		String value = Arrays.stream(BOOLEAN_OPERATORS.matcher(text).replaceAll(" ").split("\\s+"))
			.filter(word -> word.length() >= MIN_FULLTEXT_LENGTH)
			.filter(word -> !STOPWORDS.contains(word.toLowerCase(Locale.ROOT)))
			.collect(Collectors.joining(" "));
		return value.isEmpty() ? null : value;
	}

	// 예외 클래스, 오류 코드, HTTP 상태 순서로 처음 찾은 값. 패키지 이름은 뺀다
	private static String extractFixedValue(String text) {
		Matcher exception = EXCEPTION_CLASS.matcher(text);
		if (exception.find()) {
			return exception.group(1);
		}
		Matcher code = ERROR_CODE.matcher(text);
		if (code.find()) {
			return code.group(1);
		}
		Matcher status = HTTP_STATUS.matcher(text);
		if (status.find()) {
			return status.group(1) != null ? status.group(1) : status.group(2);
		}
		return null;
	}
}
