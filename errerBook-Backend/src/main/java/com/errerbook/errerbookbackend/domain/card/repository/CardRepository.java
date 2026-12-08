package com.errerbook.errerbookbackend.domain.card.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.errerbook.errerbookbackend.domain.card.entity.Card;

public interface CardRepository extends JpaRepository<Card, Long> {

	// 오류 상세 카드 덱. 점수 높은 순, 삭제 카드는 @SQLRestriction으로 빠짐
	@Query("""
		select c from Card c
		join fetch c.user
		where c.errorEntry.id = :errorEntryId
		order by c.score desc, c.id asc
		""")
	List<Card> findDeck(Long errorEntryId);
}
