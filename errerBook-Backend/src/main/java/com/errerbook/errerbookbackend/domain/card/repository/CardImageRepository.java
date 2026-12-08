package com.errerbook.errerbookbackend.domain.card.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.errerbook.errerbookbackend.domain.card.entity.CardImage;

public interface CardImageRepository extends JpaRepository<CardImage, Long> {
}
