package com.errerbook.errerbookbackend.domain.book;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import org.hibernate.annotations.CreationTimestamp;

import com.errerbook.errerbookbackend.common.persistence.IdentifiedEntity;

@Entity
@Table(name = "books")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Book extends IdentifiedEntity {

	@Column(nullable = false, length = 5, unique = true)
	private String code;

	@Column(nullable = false, length = 30, unique = true)
	private String name;

	@Column(name = "logo_url")
	private String logoUrl;

	@CreationTimestamp
	@Column(name = "created_at", nullable = false, updatable = false)
	private LocalDateTime createdAt;

	public Book(String code, String name, String logoUrl) {
		this.code = code;
		this.name = name;
		this.logoUrl = logoUrl;
	}
}
