package com.errerbook.errerbookbackend.domain.card;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import com.errerbook.errerbookbackend.common.persistence.IdentifiedEntity;

@Entity
@Table(name = "card_links")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CardLink extends IdentifiedEntity {

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "card_id", nullable = false)
	private Card card;

	@Column(name = "sort_order", nullable = false)
	private int sortOrder;

	@Column(nullable = false, length = 500)
	private String url;

	public CardLink(Card card, int sortOrder, String url) {
		this.card = card;
		this.sortOrder = sortOrder;
		this.url = url;
	}
}
