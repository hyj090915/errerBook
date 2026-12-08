package com.errerbook.errerbookbackend.domain.card.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.errerbook.errerbookbackend.domain.card.entity.CardStep;

public interface CardStepRepository extends JpaRepository<CardStep, Long> {
}
