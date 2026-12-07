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
@Table(name = "card_images")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CardImage extends IdentifiedEntity {

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "card_id", nullable = false)
	private Card card;

	@Column(name = "sort_order", nullable = false)
	private int sortOrder;

	@Column(name = "s3_key", nullable = false, unique = true)
	private String s3Key;

	public CardImage(Card card, int sortOrder, String s3Key) {
		this.card = card;
		this.sortOrder = sortOrder;
		this.s3Key = s3Key;
	}
}
