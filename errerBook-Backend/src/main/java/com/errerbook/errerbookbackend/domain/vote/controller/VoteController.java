package com.errerbook.errerbookbackend.domain.vote.controller;

import jakarta.validation.Valid;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

import com.errerbook.errerbookbackend.domain.vote.dto.request.VoteRequest;
import com.errerbook.errerbookbackend.domain.vote.dto.response.VoteResponse;
import com.errerbook.errerbookbackend.domain.vote.service.VoteService;
import com.errerbook.errerbookbackend.global.security.LoginUser;

@RestController
@RequestMapping("/api/cards/{cardId}/vote")
@RequiredArgsConstructor
public class VoteController {

	private final VoteService voteService;

	@PutMapping
	public VoteResponse vote(@PathVariable Long cardId, @AuthenticationPrincipal Jwt jwt,
			@Valid @RequestBody VoteRequest request) {
		return voteService.vote(cardId, LoginUser.id(jwt), request.type());
	}

	@DeleteMapping
	public VoteResponse cancel(@PathVariable Long cardId, @AuthenticationPrincipal Jwt jwt) {
		return voteService.cancel(cardId, LoginUser.id(jwt));
	}
}
