package com.errerbook.errerbookbackend.domain.comment.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.errerbook.errerbookbackend.domain.comment.entity.Comment;

public interface CommentRepository extends JpaRepository<Comment, Long> {

	// 카드 댓글 최신순. 삭제된 댓글은 @SQLRestriction으로 빠짐
	@Query(value = """
		select c from Comment c
		join fetch c.user
		where c.card.id = :cardId
		order by c.createdAt desc, c.id desc
		""",
		countQuery = "select count(c) from Comment c where c.card.id = :cardId")
	Page<Comment> findPageByCardId(Long cardId, Pageable pageable);
}
