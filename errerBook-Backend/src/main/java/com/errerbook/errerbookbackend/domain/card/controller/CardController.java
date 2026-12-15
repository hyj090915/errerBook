package com.errerbook.errerbookbackend.domain.card.controller;

import java.time.Duration;
import java.util.UUID;

import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

import com.errerbook.errerbookbackend.domain.card.dto.response.CardDetailResponse;
import com.errerbook.errerbookbackend.domain.card.service.CardService;
import com.errerbook.errerbookbackend.global.security.LoginUser;

@RestController
@RequestMapping("/api/cards")
@RequiredArgsConstructor
public class CardController {

	static final String GUEST_KEY_COOKIE = "guest_key";

	private final CardService cardService;

	@GetMapping("/{cardId}")
	public CardDetailResponse findDetail(
		@PathVariable Long cardId,
		@AuthenticationPrincipal Jwt jwt,
		@CookieValue(name = GUEST_KEY_COOKIE, required = false) String guestKeyCookie,
		HttpServletResponse response
	) {
		Long viewerId = LoginUser.idOrNull(jwt);
		if (viewerId != null) {
			return cardService.findDetail(cardId, viewerId, null);
		}
		UUID guestKey = parse(guestKeyCookie);
		if (guestKey == null) {
			guestKey = UUID.randomUUID();
			response.addHeader(HttpHeaders.SET_COOKIE, ResponseCookie.from(GUEST_KEY_COOKIE, guestKey.toString())
				.path("/")
				.httpOnly(true)
				.sameSite("Lax")
				.maxAge(Duration.ofDays(365))
				.build()
				.toString());
		}
		return cardService.findDetail(cardId, null, guestKey);
	}

	// 형식이 틀린 쿠키는 없는 것으로 보고 새로 발급한다
	private static UUID parse(String value) {
		if (value == null) {
			return null;
		}
		try {
			return UUID.fromString(value);
		} catch (IllegalArgumentException e) {
			return null;
		}
	}
}
