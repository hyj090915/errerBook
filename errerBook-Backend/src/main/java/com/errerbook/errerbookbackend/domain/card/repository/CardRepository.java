package com.errerbook.errerbookbackend.domain.card.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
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

	// 카드 상세. 작성자를 함께 가져온다
	@Query("select c from Card c join fetch c.user where c.id = :cardId")
	Optional<Card> findDetail(Long cardId);

	@Query("select c.errorEntry.id from Card c where c.id = :cardId")
	Optional<Long> findErrorEntryId(Long cardId);

	// 대표 카드 후보. 삭제 안 된 카드 중 점수 1등
	Optional<Card> findFirstByErrorEntryIdOrderByScoreDescIdAsc(Long errorEntryId);

	@Modifying(flushAutomatically = true, clearAutomatically = true)
	@Query("update Card c set c.viewCount = c.viewCount + 1 where c.id = :cardId")
	int incrementViewCount(Long cardId);

	@Query("select c.viewCount from Card c where c.id = :cardId")
	int findViewCount(Long cardId);

	@Modifying(flushAutomatically = true, clearAutomatically = true)
	@Query("""
		update Card c
		set c.likeCount = c.likeCount + :likeDelta, c.dislikeCount = c.dislikeCount + :dislikeDelta
		where c.id = :cardId
		""")
	int adjustVoteCounts(Long cardId, int likeDelta, int dislikeDelta);

	// 점수 = (like - dislike) * 2 + ln(view + 1)
	@Modifying(flushAutomatically = true, clearAutomatically = true)
	@Query(value = "UPDATE cards SET score = (like_count - dislike_count) * 2 + LN(view_count + 1) WHERE id = :cardId",
		nativeQuery = true)
	int recalculateScore(Long cardId);
}
