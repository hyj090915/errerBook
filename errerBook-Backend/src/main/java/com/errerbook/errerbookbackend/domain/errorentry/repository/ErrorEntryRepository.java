package com.errerbook.errerbookbackend.domain.errorentry.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.errerbook.errerbookbackend.domain.errorentry.entity.ErrorEntry;

public interface ErrorEntryRepository extends JpaRepository<ErrorEntry, Long> {
}
