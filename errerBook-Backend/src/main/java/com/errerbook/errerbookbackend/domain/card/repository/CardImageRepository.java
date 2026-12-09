package com.errerbook.errerbookbackend.domain.card.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.errerbook.errerbookbackend.domain.card.entity.CardImage;

public interface CardImageRepository extends JpaRepository<CardImage, Long> {

	List<CardImage> findByCardIdOrderBySortOrderAsc(Long cardId);
}
