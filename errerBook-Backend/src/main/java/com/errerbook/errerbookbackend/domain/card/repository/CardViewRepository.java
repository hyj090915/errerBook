package com.errerbook.errerbookbackend.domain.card.repository;

import java.time.LocalDate;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import com.errerbook.errerbookbackend.domain.card.entity.CardView;

// 조회 기록. 같은 날 같은 사람이 다시 보면 유니크 키에 걸려 0을 반환한다 (INSERT IGNORE)
public interface CardViewRepository extends JpaRepository<CardView, Long> {

	@Modifying
	@Query(value = "INSERT IGNORE INTO card_views (card_id, user_id, view_date) VALUES (:cardId, :userId, :viewDate)",
		nativeQuery = true)
	int insertUserView(Long cardId, Long userId, LocalDate viewDate);

	@Modifying
	@Query(value = "INSERT IGNORE INTO card_views (card_id, guest_key, view_date) VALUES (:cardId, :guestKey, :viewDate)",
		nativeQuery = true)
	int insertGuestView(Long cardId, String guestKey, LocalDate viewDate);
}
