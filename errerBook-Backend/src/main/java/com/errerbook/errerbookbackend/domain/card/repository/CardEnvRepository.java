package com.errerbook.errerbookbackend.domain.card.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.errerbook.errerbookbackend.domain.card.entity.CardEnv;

public interface CardEnvRepository extends JpaRepository<CardEnv, Long> {

	List<CardEnv> findByCardIdOrderBySortOrderAsc(Long cardId);
}
