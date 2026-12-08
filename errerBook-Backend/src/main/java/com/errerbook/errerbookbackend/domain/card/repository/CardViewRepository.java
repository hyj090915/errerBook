package com.errerbook.errerbookbackend.domain.card.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.errerbook.errerbookbackend.domain.card.entity.CardView;

public interface CardViewRepository extends JpaRepository<CardView, Long> {
}
