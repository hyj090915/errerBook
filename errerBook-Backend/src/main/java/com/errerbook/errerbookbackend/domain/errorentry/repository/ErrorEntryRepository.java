package com.errerbook.errerbookbackend.domain.errorentry.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.errerbook.errerbookbackend.domain.errorentry.entity.ErrorEntry;

public interface ErrorEntryRepository extends JpaRepository<ErrorEntry, Long> {

	// 오류 상세. 책, 카테고리, 최초 발견자를 함께 가져오고 삭제된 오류는 제외
	@Query("""
		select e from ErrorEntry e
		join fetch e.book
		join fetch e.category
		join fetch e.firstFinder
		where e.id = :errorId and e.deletedAt is null
		""")
	Optional<ErrorEntry> findDetail(Long errorId);
}
