package com.errerbook.errerbookbackend.domain.category;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.errerbook.errerbookbackend.common.persistence.IdentifiedEntity;

@Entity
@Table(name = "categories")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Category extends IdentifiedEntity {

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
