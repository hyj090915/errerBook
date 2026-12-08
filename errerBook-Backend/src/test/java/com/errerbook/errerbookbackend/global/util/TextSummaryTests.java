package com.errerbook.errerbookbackend.global.util;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class TextSummaryTests {

	@Test
	void keepsShortTextAndNull() {
		assertThat(TextSummary.summarize("짧은 원인이에요.")).isEqualTo("짧은 원인이에요.");
		assertThat(TextSummary.summarize(null)).isNull();
	}

	@Test
	void cutsAtLastPeriodBetween40And60() {
		String text = "가".repeat(45) + "." + "나".repeat(30);
		assertThat(TextSummary.summarize(text)).isEqualTo("가".repeat(45) + ".");
	}

	@Test
	void cutsAtNewlineWithoutKeepingIt() {
		String text = "가".repeat(50) + "\n" + "나".repeat(30);
		assertThat(TextSummary.summarize(text)).isEqualTo("가".repeat(50));
	}

	@Test
	void addsEllipsisWhenNoBreak() {
		String text = "가".repeat(30) + "." + "나".repeat(50);
		assertThat(TextSummary.summarize(text)).isEqualTo(text.substring(0, 60) + "…");
	}
}
