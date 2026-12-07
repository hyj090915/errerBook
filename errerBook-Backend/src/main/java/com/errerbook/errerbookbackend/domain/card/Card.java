package com.errerbook.errerbookbackend.domain.card;

import java.time.LocalDateTime;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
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

import com.errerbook.errerbookbackend.common.persistence.IdentifiedEntity;
import com.errerbook.errerbookbackend.domain.errorentry.ErrorEntry;
import com.errerbook.errerbookbackend.domain.user.User;

@Entity
@Table(name = "cards")
@DynamicUpdate
@SQLDelete(sql = "UPDATE cards SET deleted_at = CURRENT_TIMESTAMP WHERE id = ? AND deleted_at IS NULL")
@SQLRestriction("deleted_at IS NULL")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Card extends IdentifiedEntity {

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
}
