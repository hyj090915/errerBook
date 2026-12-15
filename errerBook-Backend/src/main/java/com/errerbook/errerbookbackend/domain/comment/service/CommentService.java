package com.errerbook.errerbookbackend.domain.comment.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

import com.errerbook.errerbookbackend.domain.card.entity.Card;
import com.errerbook.errerbookbackend.domain.card.repository.CardRepository;
import com.errerbook.errerbookbackend.domain.comment.dto.response.CommentResponse;
import com.errerbook.errerbookbackend.domain.comment.entity.Comment;
import com.errerbook.errerbookbackend.domain.comment.repository.CommentRepository;
import com.errerbook.errerbookbackend.domain.user.dto.response.AuthorResponse;
import com.errerbook.errerbookbackend.domain.user.entity.User;
import com.errerbook.errerbookbackend.domain.user.repository.UserRepository;
import com.errerbook.errerbookbackend.global.common.PageInfo;
import com.errerbook.errerbookbackend.global.common.PageResponse;
import com.errerbook.errerbookbackend.global.exception.BusinessException;
import com.errerbook.errerbookbackend.global.exception.ErrorCode;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CommentService {

	private static final int MAX_PAGE_SIZE = 100;

	private final CardRepository cardRepository;
	private final CommentRepository commentRepository;
	private final UserRepository userRepository;

	// viewerId는 로그인 사용자. 비로그인이면 null
	public PageResponse<CommentResponse> findPage(Long cardId, Long viewerId, int page, int size) {
		if (page < 0 || size < 1 || size > MAX_PAGE_SIZE) {
			throw new BusinessException(ErrorCode.INVALID_INPUT, "page는 0 이상, size는 1~100 사이여야 합니다.");
		}
		if (!cardRepository.existsById(cardId)) {
			throw new BusinessException(ErrorCode.CARD_NOT_FOUND);
		}
		Page<Comment> result = commentRepository.findPageByCardId(cardId, PageRequest.of(page, size));
		return new PageResponse<>(
			result.getContent().stream().map(comment -> toResponse(comment, viewerId)).toList(),
			new PageInfo(result.getNumber(), result.getSize(), result.getTotalElements(), result.getTotalPages()));
	}

	@Transactional
	public CommentResponse create(Long cardId, Long userId, String content) {
		Card card = cardRepository.findById(cardId)
			.orElseThrow(() -> new BusinessException(ErrorCode.CARD_NOT_FOUND));
		// 토큰은 맞는데 사용자가 없으면 다시 로그인하게 한다
		User user = userRepository.findById(userId)
			.orElseThrow(() -> new BusinessException(ErrorCode.INVALID_TOKEN));
		Comment comment = commentRepository.saveAndFlush(new Comment(card, user, content.strip()));
		return toResponse(comment, userId);
	}

	@Transactional
	public CommentResponse update(Long commentId, Long userId, String content) {
		Comment comment = findOwnComment(commentId, userId);
		comment.setContent(content.strip());
		// 수정 시각(updated_at)을 응답에 담으려고 바로 반영한다
		commentRepository.flush();
		return toResponse(comment, userId);
	}

	// @SQLDelete로 deleted_at만 채우는 소프트 삭제
	@Transactional
	public void delete(Long commentId, Long userId) {
		commentRepository.delete(findOwnComment(commentId, userId));
	}

	private Comment findOwnComment(Long commentId, Long userId) {
		Comment comment = commentRepository.findById(commentId)
			.orElseThrow(() -> new BusinessException(ErrorCode.COMMENT_NOT_FOUND));
		if (!comment.getUser().getId().equals(userId)) {
			throw new BusinessException(ErrorCode.NOT_AUTHOR);
		}
		return comment;
	}

	private static CommentResponse toResponse(Comment comment, Long viewerId) {
		Long authorId = comment.getUser().getId();
		return new CommentResponse(comment.getId(), comment.getContent(),
			new AuthorResponse(authorId, comment.getUser().getNickname()),
			comment.getCreatedAt(), comment.getUpdatedAt(), authorId.equals(viewerId));
	}
}
