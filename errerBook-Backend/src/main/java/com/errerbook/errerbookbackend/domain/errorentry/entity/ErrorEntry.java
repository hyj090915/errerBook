package com.errerbook.errerbookbackend.domain.errorentry.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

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

import com.errerbook.errerbookbackend.domain.book.entity.Book;
import com.errerbook.errerbookbackend.domain.card.entity.Card;
import com.errerbook.errerbookbackend.domain.card.entity.RawType;
import com.errerbook.errerbookbackend.domain.category.entity.Category;
import com.errerbook.errerbookbackend.domain.user.entity.User;

@Entity
@Table(name = "error_entries")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ErrorEntry {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "book_id", nullable = false)
	private Book book;

	@Column(nullable = false)
	private int number;

	@Column(nullable = false, length = 100)
	private String name;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "category_id", nullable = false)
	private Category category;

	@Setter
	@Column(name = "fixed_value", length = 150)
	private String fixedValue;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private Difficulty difficulty;

	@Column(nullable = false, length = 300)
	private String snapshot;

	@Enumerated(EnumType.STRING)
	@Column(name = "snapshot_type", nullable = false)
	private RawType snapshotType;

	@Setter
	@Column(name = "ai_confidence", precision = 3, scale = 2)
	private BigDecimal aiConfidence;

	@Setter
	@Column(name = "ai_edited", nullable = false)
	private boolean aiEdited;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "first_finder_id", nullable = false)
	private User firstFinder;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "representative_card_id")
	private Card representativeCard;

	@Column(name = "representative_score")
	private Double representativeScore;

	@CreationTimestamp
	@Column(name = "created_at", nullable = false, updatable = false)
	private LocalDateTime createdAt;

	@Column(name = "deleted_at")
	private LocalDateTime deletedAt;

	public ErrorEntry(Book book, int number, String name, Category category, Difficulty difficulty,
			String snapshot, RawType snapshotType, User firstFinder) {
		this.book = book;
		this.number = number;
		this.name = name;
		this.category = category;
		this.difficulty = difficulty;
		this.snapshot = snapshot;
		this.snapshotType = snapshotType;
		this.firstFinder = firstFinder;
	}

	public void assignRepresentativeCard(Card card) {
		this.representativeCard = card;
		this.representativeScore = card == null ? null : card.getScore();
	}
}
