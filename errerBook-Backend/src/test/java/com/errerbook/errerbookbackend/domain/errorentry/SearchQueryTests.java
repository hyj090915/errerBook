package com.errerbook.errerbookbackend.domain.errorentry;

import org.junit.jupiter.api.Test;

import com.errerbook.errerbookbackend.domain.errorentry.service.SearchQuery;

import static org.assertj.core.api.Assertions.assertThat;

class SearchQueryTests {

	@Test
	void extractsSimpleExceptionNameAndRemovesIds() {
		SearchQuery query = SearchQuery.parse(
			"org.hibernate.LazyInitializationException: could not initialize proxy [com.example.User#3] - no Session");
		assertThat(query.fixedValue()).isEqualTo("LazyInitializationException");
		assertThat(query.fulltext()).doesNotContain("#3");
	}

	@Test
	void extractsDatabaseErrorCode() {
		assertThat(SearchQuery.parse("ERROR 1062 (23000): Duplicate entry 'a' for key 'uq'").fixedValue())
			.isEqualTo("1062");
	}

	@Test
	void removesFileLineNumbersAndPaths() {
		SearchQuery query = SearchQuery.parse(
			"NullPointerException at com.example.Foo.run(Foo.java:42) in /Users/dev/project/src/Foo.java");
		assertThat(query.fixedValue()).isEqualTo("NullPointerException");
		assertThat(query.fulltext()).doesNotContain(":42").doesNotContain("/Users");
	}

	@Test
	void extractsHttpStatus() {
		assertThat(SearchQuery.parse("요청하면 HTTP 404 응답이 와요").fixedValue()).isEqualTo("404");
		assertThat(SearchQuery.parse("GET /api/books 500 Internal Server Error").fixedValue()).isEqualTo("500");
	}

	@Test
	void removesTimestampsAndUuids() {
		SearchQuery query = SearchQuery.parse(
			"2026-12-08T14:08:55.242+09:00 request 3f2b8c1e-1a2b-4c3d-8e9f-0a1b2c3d4e5f failed");
		assertThat(query.fixedValue()).isNull();
		assertThat(query.fulltext()).isEqualTo("request failed");
		assertThat(SearchQuery.parse("could not initialize proxy - no Session").fulltext())
			.isEqualTo("initialize proxy Session");
	}

	@Test
	void skipsFulltextForTooShortQuery() {
		assertThat(SearchQuery.parse("a").fulltext()).isNull();
	}

	@Test
	void removesBooleanModeOperators() {
		assertThat(SearchQuery.parse("! [rejected] main -> main (non-fast-forward)").fulltext())
			.isEqualTo("[rejected] main main non fast forward");
		assertThat(SearchQuery.toFulltext("\"+-")).isNull();
	}
}
