package com.errerbook.errerbookbackend;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("local")
class SampleDataTests {

	@Autowired
	private JdbcTemplate jdbc;

	@Test
	void representativeIsTopScoreLiveCardOrNullWhenNoCards() {
		Integer mismatches = jdbc.queryForObject("""
			SELECT COUNT(*) FROM error_entries e
			LEFT JOIN (
			    SELECT error_entry_id, id, score,
			           ROW_NUMBER() OVER (PARTITION BY error_entry_id ORDER BY score DESC, id) AS rn
			    FROM cards WHERE deleted_at IS NULL
			) top ON top.error_entry_id = e.id AND top.rn = 1
			WHERE NOT (e.representative_card_id <=> top.id)
			   OR NOT (e.representative_score <=> top.score)
			""", Integer.class);
		assertThat(mismatches).isZero();
	}

	@Test
	void coversManyFewAndNoCards() {
		assertThat(jdbc.queryForList("""
			SELECT COUNT(c.id) FROM error_entries e
			LEFT JOIN cards c ON c.error_entry_id = e.id AND c.deleted_at IS NULL
			GROUP BY e.id
			""", Integer.class))
			.contains(0, 1, 5);
	}

	@Test
	void hasNoSelfVotesAndCountsMatchVotes() {
		assertThat(jdbc.queryForObject(
			"SELECT COUNT(*) FROM votes v JOIN cards c ON c.id = v.card_id WHERE v.user_id = c.user_id",
			Integer.class)).isZero();
		assertThat(jdbc.queryForObject("""
			SELECT COUNT(*) FROM cards c
			WHERE c.like_count <> (SELECT COUNT(*) FROM votes v WHERE v.card_id = c.id AND v.type = 'LIKE')
			   OR c.dislike_count <> (SELECT COUNT(*) FROM votes v WHERE v.card_id = c.id AND v.type = 'DISLIKE')
			""", Integer.class)).isZero();
	}

	@Test
	void hasFoldedCard() {
		assertThat(jdbc.queryForObject(
			"SELECT COUNT(*) FROM cards WHERE dislike_count - like_count >= 3 AND dislike_count >= 15",
			Integer.class)).isPositive();
	}

	@Test
	void numbersAreContiguousPerBook() {
		assertThat(jdbc.queryForObject("""
			SELECT COUNT(*) FROM (
			    SELECT book_id FROM error_entries GROUP BY book_id HAVING MAX(number) <> COUNT(*) OR MIN(number) <> 1
			) gaps
			""", Integer.class)).isZero();
	}
}
