package com.errerbook.errerbookbackend.domain.card.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.errerbook.errerbookbackend.domain.card.entity.Card;

public interface CardRepository extends JpaRepository<Card, Long> {
}
