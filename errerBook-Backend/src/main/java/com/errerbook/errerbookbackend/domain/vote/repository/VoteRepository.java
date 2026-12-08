package com.errerbook.errerbookbackend.domain.vote.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.errerbook.errerbookbackend.domain.vote.entity.Vote;

public interface VoteRepository extends JpaRepository<Vote, Long> {
}
