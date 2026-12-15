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

	// 새 도감 번호를 정할 때 쓴다. 책에 오류가 없으면 0
	@Query("select coalesce(max(e.number), 0) from ErrorEntry e where e.book.id = :bookId")
	int findMaxNumber(Long bookId);
}
