package com.errerbook.errerbookbackend.domain.errorentry;

import org.junit.jupiter.api.Test;

import com.errerbook.errerbookbackend.domain.errorentry.service.Snapshot;

import static org.assertj.core.api.Assertions.assertThat;

class SnapshotTests {

	@Test
	void picksLineWithFixedValue() {
		String raw = """

			2026-12-15 ERROR 123 --- [main] o.s.boot.SpringApplication : Application run failed
			org.springframework.beans.factory.BeanCreationException:   Error creating bean
			    at org.example.Main.main(Main.java:10)
			""";
		assertThat(Snapshot.of(raw, "BeanCreationException"))
			.isEqualTo("org.springframework.beans.factory.BeanCreationException: Error creating bean");
	}

	@Test
	void fallsBackToFirstLine() {
		assertThat(Snapshot.of("\n  버튼을 눌러도   반응이 없음\n두 번째 줄", null)).isEqualTo("버튼을 눌러도 반응이 없음");
		assertThat(Snapshot.of("첫 줄\nX", "없는값")).isEqualTo("첫 줄");
	}

	@Test
	void cutsAt300() {
		String result = Snapshot.of("가".repeat(500), null);
		assertThat(result).hasSize(300).endsWith("…");
	}
}
