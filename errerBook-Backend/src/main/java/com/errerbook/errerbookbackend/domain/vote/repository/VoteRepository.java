package com.errerbook.errerbookbackend.domain.vote.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.errerbook.errerbookbackend.domain.vote.entity.Vote;

public interface VoteRepository extends JpaRepository<Vote, Long> {

	Optional<Vote> findByCardIdAndUserId(Long cardId, Long userId);
}
