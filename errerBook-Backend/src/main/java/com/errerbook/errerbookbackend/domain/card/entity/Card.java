package com.errerbook.errerbookbackend.domain.card.entity;

import java.time.LocalDateTime;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.DynamicUpdate;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import org.hibernate.annotations.UpdateTimestamp;

import com.errerbook.errerbookbackend.domain.errorentry.entity.ErrorEntry;
import com.errerbook.errerbookbackend.domain.user.entity.User;

@Entity
@Table(name = "cards")
@DynamicUpdate // UPDATE할 때 전체 컬럼 대신 실제로 바뀐 컬럼만 SQL에 넣는다.
@SQLDelete(sql = "UPDATE cards SET deleted_at = CURRENT_TIMESTAMP WHERE id = ? AND deleted_at IS NULL")
// 엔티티를 삭제하면 DELETE 대신 deleted_at에 지금 시각을 넣는 UPDATE를 실행해요.
@SQLRestriction("deleted_at IS NULL") //이 엔티티를 조회하는 모든 쿼리에 deleted_at IS NULL 조건을 자동으로 붙여서 삭제된 행을 숨겨요.
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Card {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "error_entry_id", nullable = false)
	private ErrorEntry errorEntry;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "user_id", nullable = false)
	private User user;

	@Setter
	@Column(nullable = false, length = 100)
	private String title;

	@Setter
	@Enumerated(EnumType.STRING)
	@Column(name = "raw_type", nullable = false)
	private RawType rawType;

	@Setter
	@Column(name = "raw_text", nullable = false, columnDefinition = "TEXT")
	private String rawText;

	@Setter
	@Column(name = "stack_trace", columnDefinition = "MEDIUMTEXT")
	private String stackTrace;

	@Setter
	@Column(name = "code_lang", length = 20)
	private String codeLang;

	@Setter
	@Column(name = "code_file", length = 100)
	private String codeFile;

	@Setter
	@Column(columnDefinition = "TEXT")
	private String code;

	@Setter
	@Column(name = "run_command")
	private String runCommand;

	@Setter
	@Enumerated(EnumType.STRING)
	@Column(name = "http_method")
	private HttpMethod httpMethod;

	@Setter
	@Column(name = "http_path")
	private String httpPath;

	@Setter
	@Column(name = "http_status")
	private Short httpStatus;

	@Setter
	@Column(name = "http_request_body", columnDefinition = "TEXT")
	private String httpRequestBody;

	@Setter
	@Column(name = "http_response_body", columnDefinition = "TEXT")
	private String httpResponseBody;

	@Setter
	@Column(name = "config_file", length = 50)
	private String configFile;

	@Setter
	@Column(name = "config_content", columnDefinition = "TEXT")
	private String configContent;

	@Setter
	@Column(name = "expected_result", columnDefinition = "TEXT")
	private String expectedResult;

	@Setter
	@Column(name = "actual_result", columnDefinition = "TEXT")
	private String actualResult;

	@Setter
	@Column(columnDefinition = "TEXT")
	private String cause;

	@Setter
	@Column(columnDefinition = "TEXT")
	private String solution;

	@Column(name = "like_count", nullable = false)
	private int likeCount;

	@Column(name = "dislike_count", nullable = false)
	private int dislikeCount;

	@Column(name = "view_count", nullable = false)
	private int viewCount;

	@Column(nullable = false)
	private double score;

	@CreationTimestamp
	@Column(name = "created_at", nullable = false, updatable = false)
	private LocalDateTime createdAt;

	@UpdateTimestamp
	@Column(name = "updated_at", nullable = false)
	private LocalDateTime updatedAt;

	@Column(name = "deleted_at", insertable = false, updatable = false)
	private LocalDateTime deletedAt;

	public Card(ErrorEntry errorEntry, User user, String title, RawType rawType, String rawText) {
		this.errorEntry = errorEntry;
		this.user = user;
		this.title = title;
		this.rawType = Objects.requireNonNull(rawType);
		this.rawText = rawText;
	}

	public Card(ErrorEntry errorEntry, User user, String title, String rawText) {
		this(errorEntry, user, title, RawType.RAW, rawText);
	}

	// 접힘 규칙: dislike - like >= 3 그리고 dislike >= 15
	public boolean isFolded() {
		return dislikeCount - likeCount >= 3 && dislikeCount >= 15;
	}
}
