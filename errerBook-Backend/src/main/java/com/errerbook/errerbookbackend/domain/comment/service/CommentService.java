package com.errerbook.errerbookbackend.domain.comment.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

import com.errerbook.errerbookbackend.domain.card.repository.CardRepository;
import com.errerbook.errerbookbackend.domain.comment.dto.response.CommentResponse;
import com.errerbook.errerbookbackend.domain.comment.entity.Comment;
import com.errerbook.errerbookbackend.domain.comment.repository.CommentRepository;
import com.errerbook.errerbookbackend.domain.user.dto.response.AuthorResponse;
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

	// viewerId는 로그인 사용자(인증 전이라 지금은 항상 null)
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

	private static CommentResponse toResponse(Comment comment, Long viewerId) {
		Long authorId = comment.getUser().getId();
		return new CommentResponse(comment.getId(), comment.getContent(),
			new AuthorResponse(authorId, comment.getUser().getNickname()),
			comment.getCreatedAt(), comment.getUpdatedAt(), authorId.equals(viewerId));
	}
}
