package com.errerbook.errerbookbackend.domain.card.repository;

import com.errerbook.errerbookbackend.domain.card.entity.CardEnv;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CardEnvRepository extends JpaRepository<CardEnv, Long> {
}
