package com.errerbook.errerbookbackend.domain.errorentry.repository;

import java.util.List;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import lombok.RequiredArgsConstructor;

import com.errerbook.errerbookbackend.domain.card.entity.RawType;
import com.errerbook.errerbookbackend.domain.category.dto.response.CategoryResponse;
import com.errerbook.errerbookbackend.domain.errorentry.dto.response.ErrorListItemResponse;
import com.errerbook.errerbookbackend.domain.errorentry.entity.Difficulty;
import com.errerbook.errerbookbackend.domain.errorentry.service.ErrorSort;
import com.errerbook.errerbookbackend.domain.errorentry.service.SearchQuery;
import com.errerbook.errerbookbackend.domain.user.dto.response.AuthorResponse;
import com.errerbook.errerbookbackend.global.util.TextSummary;

// 오류 목록, 검색. FULLTEXT(MATCH ... AGAINST)가 필요해서 네이티브 SQL로 조회한다.
@Repository
@RequiredArgsConstructor
public class ErrorEntrySearchRepository {

	private static final String MATCH = "MATCH(e.name, e.fixed_value) AGAINST (:fulltext IN NATURAL LANGUAGE MODE)";

	private final NamedParameterJdbcTemplate jdbc;

	public record Filter(Long bookId, String categoryCode, Difficulty difficulty, String keyword, SearchQuery search) {
	}

	public record Counts(long total, long fixedMatch) {
	}

	public List<ErrorListItemResponse> findPage(Filter filter, ErrorSort sort, int offset, int limit) {
		MapSqlParameterSource params = params(filter).addValue("offset", offset).addValue("limit", limit);
		String sql = """
			SELECT e.id, e.number, e.name, e.fixed_value, e.difficulty, e.snapshot, e.snapshot_type,
			       b.code AS book_code, c.code AS category_code, c.name AS category_name,
			       c.color_hex, c.tint_hex, u.id AS finder_id, u.nickname AS finder_nickname,
			       (SELECT COUNT(*) FROM cards x WHERE x.error_entry_id = e.id AND x.deleted_at IS NULL) AS card_count,
			       r.id AS rep_id, r.like_count AS rep_like_count, r.view_count AS rep_view_count, r.cause AS rep_cause
			FROM error_entries e
			JOIN books b ON b.id = e.book_id
			JOIN categories c ON c.id = e.category_id
			JOIN users u ON u.id = e.first_finder_id
			LEFT JOIN cards r ON r.id = e.representative_card_id AND r.deleted_at IS NULL
			""" + where(filter) + " ORDER BY " + orderBy(filter, sort) + " LIMIT :limit OFFSET :offset";
		return jdbc.query(sql, params, (rs, rowNum) -> new ErrorListItemResponse(
			rs.getLong("id"),
			rs.getString("book_code") + "-" + String.format("%03d", rs.getInt("number")),
			rs.getString("name"),
			new CategoryResponse(rs.getString("category_code"), rs.getString("category_name"),
				rs.getString("color_hex"), rs.getString("tint_hex")),
			Difficulty.valueOf(rs.getString("difficulty")),
			rs.getString("fixed_value"),
			rs.getString("snapshot"),
			RawType.valueOf(rs.getString("snapshot_type")),
			new AuthorResponse(rs.getLong("finder_id"), rs.getString("finder_nickname")),
			rs.getLong("card_count"),
			rs.getObject("rep_id") == null ? null : new ErrorListItemResponse.Representative(
				rs.getInt("rep_like_count"), rs.getInt("rep_view_count"), TextSummary.summarize(rs.getString("rep_cause")))
		));
	}

	public Counts count(Filter filter) {
		String fixedMatch = hasFixedValue(filter) ? "SUM(e.fixed_value = :fixedValue)" : "0";
		String sql = "SELECT COUNT(*) AS total, COALESCE(" + fixedMatch + ", 0) AS fixed_match"
			+ " FROM error_entries e JOIN categories c ON c.id = e.category_id " + where(filter);
		return jdbc.queryForObject(sql, params(filter),
			(rs, rowNum) -> new Counts(rs.getLong("total"), rs.getLong("fixed_match")));
	}

	private MapSqlParameterSource params(Filter filter) {
		SearchQuery search = filter.search();
		return new MapSqlParameterSource()
			.addValue("bookId", filter.bookId())
			.addValue("categoryCode", filter.categoryCode())
			.addValue("difficulty", filter.difficulty() == null ? null : filter.difficulty().name())
			.addValue("keyword", filter.keyword())
			.addValue("fixedValue", search == null ? null : search.fixedValue())
			.addValue("fulltext", search == null ? null : search.fulltext());
	}

	private String where(Filter filter) {
		StringBuilder where = new StringBuilder(" WHERE e.book_id = :bookId AND e.deleted_at IS NULL");
		if (filter.categoryCode() != null) {
			where.append(" AND c.code = :categoryCode");
		}
		if (filter.difficulty() != null) {
			where.append(" AND e.difficulty = :difficulty");
		}
		if (filter.search() != null) {
			where.append(" AND (").append(searchCondition(filter)).append(")");
		}
		return where.toString();
	}

	// 고정 값 일치 또는 FULLTEXT 일치. 둘 다 못 뽑은 짧은 검색어는 이름 부분 검색으로 대신한다
	private String searchCondition(Filter filter) {
		boolean fixed = hasFixedValue(filter);
		boolean fulltext = filter.search().fulltext() != null;
		if (fixed && fulltext) {
			return "e.fixed_value = :fixedValue OR " + MATCH + " > 0";
		}
		if (fixed) {
			return "e.fixed_value = :fixedValue";
		}
		if (fulltext) {
			return MATCH + " > 0";
		}
		return "e.name LIKE CONCAT('%', :keyword, '%')";
	}

	private String orderBy(Filter filter, ErrorSort sort) {
		if (filter.search() != null) {
			String fixed = hasFixedValue(filter) ? "(e.fixed_value = :fixedValue) DESC, " : "";
			String relevance = filter.search().fulltext() != null ? MATCH + " DESC, " : "";
			return fixed + relevance + "e.representative_score DESC, e.id ASC";
		}
		return switch (sort) {
			case POPULAR -> "e.representative_score DESC, e.id ASC";
			case RECENT -> "e.created_at DESC, e.id DESC";
			case NUMBER -> "e.number ASC";
		};
	}

	private boolean hasFixedValue(Filter filter) {
		return filter.search() != null && filter.search().fixedValue() != null;
	}
}
