package com.errerbook.errerbookbackend.domain.category.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "categories")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Category {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = 20, unique = true)
	private String code;

	@Column(nullable = false, length = 20)
	private String name;

	@JdbcTypeCode(SqlTypes.CHAR)
	@Column(name = "color_hex", nullable = false, length = 7)
	private String colorHex;

	@JdbcTypeCode(SqlTypes.CHAR)
	@Column(name = "tint_hex", nullable = false, length = 7)
	private String tintHex;

	@Column(name = "sort_order", nullable = false, unique = true)
	private int sortOrder;

	public Category(String code, String name, String colorHex, String tintHex, int sortOrder) {
		this.code = code;
		this.name = name;
		this.colorHex = colorHex;
		this.tintHex = tintHex;
		this.sortOrder = sortOrder;
	}
}
