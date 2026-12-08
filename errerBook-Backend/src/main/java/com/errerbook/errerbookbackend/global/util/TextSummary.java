package com.errerbook.errerbookbackend.global.util;

// 원인, 해결 과정 요약. 앞 60자, 40~60자 사이에 줄바꿈이나 마침표가 있으면 거기서 자른다.
public final class TextSummary {

	private static final int MAX_LENGTH = 60;
	private static final int MIN_CUT = 40;

	private TextSummary() {
	}

	public static String summarize(String text) {
		if (text == null) {
			return null;
		}
		String value = text.strip();
		if (value.length() <= MAX_LENGTH) {
			return value;
		}
		// 40~60자 사이에서 가장 뒤에 있는 줄바꿈이나 마침표. 마침표는 남기고 줄바꿈은 뺀다
		for (int i = MAX_LENGTH - 1; i >= MIN_CUT - 1; i--) {
			char c = value.charAt(i);
			if (c == '\n') {
				return value.substring(0, i).strip();
			}
			if (c == '.') {
				return value.substring(0, i + 1);
			}
		}
		return value.substring(0, MAX_LENGTH) + "…";
	}
}
