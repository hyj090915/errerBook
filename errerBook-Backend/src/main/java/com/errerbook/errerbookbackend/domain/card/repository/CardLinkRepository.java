package com.errerbook.errerbookbackend.domain.card.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.errerbook.errerbookbackend.domain.card.entity.CardLink;

public interface CardLinkRepository extends JpaRepository<CardLink, Long> {
}
