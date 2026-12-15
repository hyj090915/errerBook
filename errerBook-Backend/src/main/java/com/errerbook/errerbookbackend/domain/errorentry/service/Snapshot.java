package com.errerbook.errerbookbackend.domain.errorentry.service;

import java.util.Arrays;

// 목록 카드 터미널에 보일 원문 핵심 한 줄.
// 고정 값(예외 클래스 등)이 들어 있는 첫 줄, 없으면 비어 있지 않은 첫 줄. 공백을 한 칸으로 줄이고 300자에서 자른다.
public final class Snapshot {

	static final int MAX_LENGTH = 300;

	private Snapshot() {
	}

	public static String of(String rawText, String fixedValue) {
		String[] lines = Arrays.stream(rawText.split("\\R"))
			.map(line -> line.replaceAll("\\s+", " ").strip())
			.filter(line -> !line.isEmpty())
			.toArray(String[]::new);
		if (lines.length == 0) {
			return "";
		}
		String picked = lines[0];
		if (fixedValue != null && !fixedValue.isBlank()) {
			for (String line : lines) {
				if (line.contains(fixedValue.strip())) {
					picked = line;
					break;
				}
			}
		}
		return picked.length() <= MAX_LENGTH ? picked : picked.substring(0, MAX_LENGTH - 1) + "…";
	}
}
