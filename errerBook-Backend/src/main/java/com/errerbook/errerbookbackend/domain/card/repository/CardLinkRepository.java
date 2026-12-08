package com.errerbook.errerbookbackend.domain.card.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.errerbook.errerbookbackend.domain.card.entity.CardLink;

public interface CardLinkRepository extends JpaRepository<CardLink, Long> {

	List<CardLink> findByCardIdOrderBySortOrderAsc(Long cardId);
}
