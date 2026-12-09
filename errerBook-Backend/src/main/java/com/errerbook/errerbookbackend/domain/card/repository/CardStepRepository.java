package com.errerbook.errerbookbackend.domain.card.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.errerbook.errerbookbackend.domain.card.entity.CardStep;

public interface CardStepRepository extends JpaRepository<CardStep, Long> {

	List<CardStep> findByCardIdOrderBySortOrderAsc(Long cardId);
}
