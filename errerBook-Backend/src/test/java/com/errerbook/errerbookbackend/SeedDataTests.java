package com.errerbook.errerbookbackend;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class SeedDataTests {

	@Autowired
	private JdbcTemplate jdbc;

	@Test
	void seedsCategoriesInDisplayOrder() {
		assertThat(jdbc.queryForList("SELECT code FROM categories ORDER BY sort_order", String.class))
			.containsExactly("SYNTAX", "TYPE", "RUNTIME", "CONFIG", "DEPENDENCY",
				"NETWORK", "DB", "LOGIC", "STYLE", "UNCLASSIFIED");
	}

	@Test
	void seedsBooks() {
		assertThat(jdbc.queryForList("SELECT code FROM books", String.class))
			.containsExactlyInAnyOrder("SPR", "RCT", "DB", "JAVA", "GIT", "PY", "INF",
				"NODE", "DKR", "LNX", "C", "TS", "ETC");
	}

	@Test
	void fillsLogoUrlForEveryBookExceptEtc() {
		assertThat(jdbc.queryForList("SELECT code FROM books WHERE logo_url IS NULL", String.class))
			.containsExactly("ETC");
	}
}
