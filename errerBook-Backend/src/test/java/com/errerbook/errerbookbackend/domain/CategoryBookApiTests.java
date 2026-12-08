package com.errerbook.errerbookbackend.domain;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.transaction.annotation.Transactional;

import com.errerbook.errerbookbackend.domain.book.entity.Book;
import com.errerbook.errerbookbackend.domain.card.entity.RawType;
import com.errerbook.errerbookbackend.domain.category.entity.Category;
import com.errerbook.errerbookbackend.domain.errorentry.entity.Difficulty;
import com.errerbook.errerbookbackend.domain.errorentry.entity.ErrorEntry;
import com.errerbook.errerbookbackend.domain.user.entity.User;

import static org.assertj.core.api.Assertions.assertThat;

// 시드나 다른 테스트 데이터와 섞이지 않도록 "테스트북"으로 시작하는 책만 만들어 검색으로 좁혀서 확인한다.
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class CategoryBookApiTests {

	@Autowired
	private MockMvcTester mvc;

	@Autowired
	private EntityManager entities;

	@Autowired
	private JdbcTemplate jdbc;

	private Book alpha;

	@BeforeEach
	void createBooks() {
		User user = persist(new User("book-api@example.org", "hashed-password", "book-api"));
		Category category = persist(new Category("BOOKTEST", "Test", "#C9423F", "#FBECEB", 2000));

		alpha = persist(new Book("TBA", "테스트북 알파", null));
		Book beta = persist(new Book("TBB", "테스트북 베타", "https://example.org/beta.svg"));
		persist(new Book("TBC", "테스트북 감마", null));

		persist(new ErrorEntry(alpha, 1, "a1", category, Difficulty.EASY, "a1", RawType.RAW, user));
		persist(new ErrorEntry(beta, 1, "b1", category, Difficulty.EASY, "b1", RawType.RAW, user));
		persist(new ErrorEntry(beta, 2, "b2", category, Difficulty.EASY, "b2", RawType.RAW, user));
		ErrorEntry deleted = persist(new ErrorEntry(beta, 3, "b3", category, Difficulty.EASY, "b3", RawType.RAW, user));
		entities.flush();
		jdbc.update("UPDATE error_entries SET deleted_at = NOW() WHERE id = ?", deleted.getId());
	}

	@Test
	void categoriesComeInSortOrder() {
		assertThat(mvc.get().uri("/api/categories"))
			.hasStatusOk()
			.bodyJson()
			.extractingPath("$[0:3].code").asArray().containsExactly("SYNTAX", "TYPE", "RUNTIME");
	}

	@Test
	void booksSortByErrorCountByDefaultAndSkipDeletedErrors() {
		var response = assertThat(mvc.get().uri("/api/books?q=테스트북")).hasStatusOk().bodyJson();
		response.extractingPath("$.content[*].code").asArray().containsExactly("TBB", "TBA", "TBC");
		response.extractingPath("$.content[*].errorCount").asArray().containsExactly(2, 1, 0);
		response.extractingPath("$.content[0].logoUrl").isEqualTo("https://example.org/beta.svg");
		response.extractingPath("$.page.totalElements").isEqualTo(3);
	}

	@Test
	void booksSortByName() {
		assertThat(mvc.get().uri("/api/books?q=테스트북&sort=name"))
			.hasStatusOk()
			.bodyJson()
			.extractingPath("$.content[*].code").asArray().containsExactly("TBC", "TBB", "TBA");
	}

	@Test
	void booksArePaged() {
		var response = assertThat(mvc.get().uri("/api/books?q=테스트북&sort=name&page=1&size=2"))
			.hasStatusOk().bodyJson();
		response.extractingPath("$.content[*].code").asArray().containsExactly("TBA");
		response.extractingPath("$.page.page").isEqualTo(1);
		response.extractingPath("$.page.size").isEqualTo(2);
		response.extractingPath("$.page.totalPages").isEqualTo(2);
	}

	@Test
	void unknownSortIsBadRequest() {
		assertThat(mvc.get().uri("/api/books?sort=popular"))
			.hasStatus(HttpStatus.BAD_REQUEST)
			.bodyJson()
			.extractingPath("$.code").isEqualTo("INVALID_INPUT");
	}

	@Test
	void bookDetailHasErrorCount() {
		var response = assertThat(mvc.get().uri("/api/books/{id}", alpha.getId())).hasStatusOk().bodyJson();
		response.extractingPath("$.code").isEqualTo("TBA");
		response.extractingPath("$.errorCount").isEqualTo(1);
	}

	@Test
	void missingBookIsNotFound() {
		assertThat(mvc.get().uri("/api/books/{id}", Long.MAX_VALUE))
			.hasStatus(HttpStatus.NOT_FOUND)
			.bodyJson()
			.extractingPath("$.code").isEqualTo("BOOK_NOT_FOUND");
	}

	private <T> T persist(T entity) {
		entities.persist(entity);
		return entity;
	}
}
