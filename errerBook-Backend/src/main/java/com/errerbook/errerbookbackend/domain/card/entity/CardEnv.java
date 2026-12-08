package com.errerbook.errerbookbackend.domain.card.entity;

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

@Entity
@Table(name = "card_envs")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CardEnv {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "card_id", nullable = false)
	private Card card;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private EnvironmentKind kind;

	@Column(nullable = false, length = 50)
	private String name;

	@Column(length = 30)
	private String version;

	@Column(name = "sort_order", nullable = false)
	private int sortOrder;

	public CardEnv(Card card, EnvironmentKind kind, String name, String version, int sortOrder) {
		this.card = card;
		this.kind = kind;
		this.name = name;
		this.version = version;
		this.sortOrder = sortOrder;
	}
}
