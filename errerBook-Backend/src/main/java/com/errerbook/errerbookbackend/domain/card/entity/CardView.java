package com.errerbook.errerbookbackend.domain.card.entity;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.errerbook.errerbookbackend.domain.user.entity.User;

@Entity
@Table(name = "card_views")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CardView {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "card_id", nullable = false)
	private Card card;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "user_id")
	private User user;

	@JdbcTypeCode(SqlTypes.CHAR)
	@Column(name = "guest_key", length = 36)
	private UUID guestKey;

	@Column(name = "view_date", nullable = false)
	private LocalDate viewDate;

	private CardView(Card card, User user, UUID guestKey, LocalDate viewDate) {
		this.card = card;
		this.user = user;
		this.guestKey = guestKey;
		this.viewDate = viewDate;
	}

	public static CardView forUser(Card card, User user, LocalDate viewDate) {
		return new CardView(card, Objects.requireNonNull(user), null, viewDate);
	}

	public static CardView forGuest(Card card, UUID guestKey, LocalDate viewDate) {
		return new CardView(card, null, Objects.requireNonNull(guestKey), viewDate);
	}
}
