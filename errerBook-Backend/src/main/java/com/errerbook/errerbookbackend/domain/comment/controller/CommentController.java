package com.errerbook.errerbookbackend.domain.comment.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

import com.errerbook.errerbookbackend.domain.comment.dto.response.CommentResponse;
import com.errerbook.errerbookbackend.domain.comment.service.CommentService;
import com.errerbook.errerbookbackend.global.common.PageResponse;
import com.errerbook.errerbookbackend.global.security.LoginUser;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CommentController {

	private final CommentService commentService;

	@GetMapping("/cards/{cardId}/comments")
	public PageResponse<CommentResponse> findPage(
		@PathVariable Long cardId,
		@AuthenticationPrincipal Jwt jwt,
		@RequestParam(defaultValue = "0") int page,
		@RequestParam(defaultValue = "20") int size
	) {
		return commentService.findPage(cardId, LoginUser.idOrNull(jwt), page, size);
	}
}
