package com.errerbook.errerbookbackend.domain.errorentry.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import lombok.RequiredArgsConstructor;

import com.errerbook.errerbookbackend.domain.card.entity.RawType;
import com.errerbook.errerbookbackend.domain.category.dto.response.CategoryResponse;
import com.errerbook.errerbookbackend.domain.errorentry.dto.response.ErrorDetailResponse.SimilarError;
import com.errerbook.errerbookbackend.domain.errorentry.dto.response.ErrorListItemResponse;
import com.errerbook.errerbookbackend.domain.errorentry.entity.Difficulty;
import com.errerbook.errerbookbackend.domain.errorentry.service.ErrorSort;
import com.errerbook.errerbookbackend.domain.errorentry.service.SearchQuery;
import com.errerbook.errerbookbackend.domain.user.dto.response.AuthorResponse;
import com.errerbook.errerbookbackend.global.util.TextSummary;

// 오류 목록, 검색, 비슷한 오류. FULLTEXT(MATCH ... AGAINST)가 필요해서 네이티브 SQL로 조회한다.
// FULLTEXT는 BOOLEAN MODE를 쓴다. ngram 파서에서 BOOLEAN MODE는 단어마다 연속 일치를 보기 때문에
// 영어 원문의 두 글자 우연 일치(NATURAL LANGUAGE MODE)로 상관없는 오류가 걸리는 문제가 없다.
@Repository
@RequiredArgsConstructor
public class ErrorEntrySearchRepository {

	private static final String ENTRY_MATCH = "MATCH(e.name, e.fixed_value) AGAINST (:fulltext IN BOOLEAN MODE)";
	private static final String CARD_MATCH = "MATCH(x.title, x.raw_text) AGAINST (:fulltext IN BOOLEAN MODE)";

	// 검색 결과로 남길 최소 점수: 1등 점수 대비 비율. 고정 값 일치는 항상 남긴다
	private static final double SEARCH_MIN_RATIO = 0.2;
	// 비슷한 오류로 남길 최소 점수: 자기 자신과의 점수 대비 비율
	private static final double SIMILAR_MIN_RATIO = 0.1;
	private static final double SAME_CATEGORY_BOOST = 1.5;

	private static final String ITEM_COLUMNS = """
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
		""";

	private final NamedParameterJdbcTemplate jdbc;

	public record Filter(Long bookId, String categoryCode, Difficulty difficulty, String keyword, SearchQuery search) {
	}

	public record Result(List<ErrorListItemResponse> content, long total, long fixedMatch) {
	}

	// 검색어 없는 목록. 필터와 정렬, 페이지를 DB에서 처리
	public Result findPage(Filter filter, ErrorSort sort, int offset, int limit) {
		MapSqlParameterSource params = params(filter).addValue("offset", offset).addValue("limit", limit);
		String orderBy = switch (sort) {
			case POPULAR -> "e.representative_score DESC, e.id ASC";
			case RECENT -> "e.created_at DESC, e.id DESC";
			case NUMBER -> "e.number ASC";
		};
		List<ErrorListItemResponse> content = jdbc.query(
			ITEM_COLUMNS + filterWhere(filter) + " ORDER BY " + orderBy + " LIMIT :limit OFFSET :offset",
			params, (rs, rowNum) -> toItem(rs));
		Long total = jdbc.queryForObject(
			"SELECT COUNT(*) FROM error_entries e JOIN categories c ON c.id = e.category_id" + filterWhere(filter),
			params, Long.class);
		return new Result(content, total == null ? 0 : total, 0);
	}

	// 검색. 순서는 고정 값 일치, FULLTEXT 점수(오류 이름과 고정 값 점수 + 카드 제목과 원문 최고 점수), 대표 점수
	public Result search(Filter filter, int offset, int limit) {
		SearchQuery search = filter.search();
		MapSqlParameterSource params = params(filter);
		String base = " FROM error_entries e JOIN categories c ON c.id = e.category_id" + filterWhere(filter);

		Set<Long> fixed = new HashSet<>();
		if (search.fixedValue() != null) {
			fixed.addAll(jdbc.queryForList("SELECT e.id" + base + " AND e.fixed_value = :fixedValue", params, Long.class));
		}
		// 오류 쪽과 카드 쪽은 인덱스가 달라 점수 크기가 다르므로, 각각 1등 점수로 나눠 0~1로 맞춘 뒤 더한다
		Map<Long, Double> scores = new HashMap<>();
		if (search.fulltext() != null) {
			Map<Long, Double> entryScores = new HashMap<>();
			jdbc.query("SELECT e.id, " + ENTRY_MATCH + " AS score" + base + " AND " + ENTRY_MATCH + " > 0",
				params, rs -> {
					entryScores.put(rs.getLong("id"), rs.getDouble("score"));
				});
			Map<Long, Double> cardScores = new HashMap<>();
			jdbc.query("SELECT x.error_entry_id AS id, MAX(" + CARD_MATCH + ") AS score"
					+ " FROM cards x JOIN error_entries e ON e.id = x.error_entry_id"
					+ " JOIN categories c ON c.id = e.category_id" + filterWhere(filter)
					+ " AND x.deleted_at IS NULL AND " + CARD_MATCH + " > 0 GROUP BY x.error_entry_id",
				params, rs -> {
					cardScores.put(rs.getLong("id"), rs.getDouble("score"));
				});
			addNormalized(scores, entryScores);
			addNormalized(scores, cardScores);
		}
		if (search.fixedValue() == null && search.fulltext() == null) {
			// 고정 값도 FULLTEXT도 못 만든 짧은 검색어는 이름 부분 검색으로 대신한다
			jdbc.queryForList("SELECT e.id" + base + " AND e.name LIKE CONCAT('%', :keyword, '%')", params, Long.class)
				.forEach(id -> scores.put(id, 0.0));
		}

		double top = scores.values().stream().mapToDouble(Double::doubleValue).max().orElse(0);
		Set<Long> matched = new HashSet<>(fixed);
		scores.forEach((id, score) -> {
			if (score >= top * SEARCH_MIN_RATIO) {
				matched.add(id);
			}
		});
		if (matched.isEmpty()) {
			return new Result(List.of(), 0, 0);
		}

		Map<Long, Double> representativeScores = new HashMap<>();
		jdbc.query("SELECT id, representative_score FROM error_entries WHERE id IN (:ids)",
			new MapSqlParameterSource("ids", matched), rs -> {
				representativeScores.put(rs.getLong("id"), (Double) rs.getObject("representative_score", Double.class));
			});
		List<Long> ordered = matched.stream()
			.sorted(Comparator.<Long, Boolean>comparing(fixed::contains).reversed()
				.thenComparing(id -> scores.getOrDefault(id, 0.0), Comparator.reverseOrder())
				.thenComparing(representativeScores::get, Comparator.nullsLast(Comparator.reverseOrder()))
				.thenComparing(Comparator.naturalOrder()))
			.toList();

		List<Long> pageIds = ordered.subList(Math.min(offset, ordered.size()), Math.min(offset + limit, ordered.size()));
		return new Result(findItems(pageIds), ordered.size(), fixed.size());
	}

	// 같은 책의 비슷한 오류. 이름 + 고정 값 FULLTEXT 점수에 같은 카테고리면 1.5배 가산.
	// 자기 자신과의 점수 대비 10% 미만은 우연 일치로 보고 뺀다. 자기 자신이 없으면(등록 2단계) 1등 점수를 기준으로 한다.
	// MySQL은 ORDER BY에서 MATCH 결과에 계산을 붙이면 범위 오류를 내서, 가산과 정렬은 Java에서 한다.
	public List<SimilarError> findSimilar(Long bookId, String text, Long categoryId, Long selfErrorId, int limit) {
		String fulltext = SearchQuery.toFulltext(text);
		if (fulltext == null) {
			return List.of();
		}
		record Candidate(SimilarError error, Long categoryId, double score) {
		}
		List<Candidate> candidates = jdbc.query(
			"SELECT e.id, e.number, e.name, e.category_id, b.code AS book_code, " + ENTRY_MATCH + " AS score"
				+ " FROM error_entries e JOIN books b ON b.id = e.book_id"
				+ " WHERE e.book_id = :bookId AND e.deleted_at IS NULL AND " + ENTRY_MATCH + " > 0",
			new MapSqlParameterSource().addValue("bookId", bookId).addValue("fulltext", fulltext),
			(rs, rowNum) -> new Candidate(
				new SimilarError(rs.getLong("id"), code(rs), rs.getString("name")),
				rs.getLong("category_id"), rs.getDouble("score")));

		double reference = candidates.stream()
			.filter(candidate -> candidate.error().errorId().equals(selfErrorId))
			.mapToDouble(Candidate::score)
			.findFirst()
			.orElseGet(() -> candidates.stream().mapToDouble(Candidate::score).max().orElse(0));
		return candidates.stream()
			.filter(candidate -> !candidate.error().errorId().equals(selfErrorId))
			.filter(candidate -> candidate.score() >= reference * SIMILAR_MIN_RATIO)
			.sorted(Comparator.comparingDouble((Candidate candidate) ->
					candidate.score() * (candidate.categoryId().equals(categoryId) ? SAME_CATEGORY_BOOST : 1))
				.reversed()
				.thenComparing(candidate -> candidate.error().errorId()))
			.limit(limit)
			.map(Candidate::error)
			.toList();
	}

	private static void addNormalized(Map<Long, Double> total, Map<Long, Double> scores) {
		double top = scores.values().stream().mapToDouble(Double::doubleValue).max().orElse(0);
		if (top > 0) {
			scores.forEach((id, score) -> total.merge(id, score / top, Double::sum));
		}
	}

	private List<ErrorListItemResponse> findItems(List<Long> ids) {
		if (ids.isEmpty()) {
			return List.of();
		}
		Map<Long, ErrorListItemResponse> items = new HashMap<>();
		jdbc.query(ITEM_COLUMNS + " WHERE e.id IN (:ids)", new MapSqlParameterSource("ids", ids), rs -> {
			ErrorListItemResponse item = toItem(rs);
			items.put(item.errorId(), item);
		});
		return ids.stream().map(items::get).toList();
	}

	private static ErrorListItemResponse toItem(ResultSet rs) throws SQLException {
		return new ErrorListItemResponse(
			rs.getLong("id"),
			code(rs),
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
				rs.getInt("rep_like_count"), rs.getInt("rep_view_count"), TextSummary.summarize(rs.getString("rep_cause"))));
	}

	private static String code(ResultSet rs) throws SQLException {
		return rs.getString("book_code") + "-" + String.format("%03d", rs.getInt("number"));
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

	private static String filterWhere(Filter filter) {
		StringBuilder where = new StringBuilder(" WHERE e.book_id = :bookId AND e.deleted_at IS NULL");
		if (filter.categoryCode() != null) {
			where.append(" AND c.code = :categoryCode");
		}
		if (filter.difficulty() != null) {
			where.append(" AND e.difficulty = :difficulty");
		}
		return where.toString();
	}
}
