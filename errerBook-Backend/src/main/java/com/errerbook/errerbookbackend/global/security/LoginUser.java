package com.errerbook.errerbookbackend.global.security;

import org.springframework.security.oauth2.jwt.Jwt;

// 컨트롤러에서 @AuthenticationPrincipal Jwt로 받은 토큰을 로그인 사용자 id로 바꾼다.
// 토큰 없이 들어온 요청이면 jwt가 null이라 null을 돌려준다.
public final class LoginUser {

	private LoginUser() {
	}

	public static Long idOrNull(Jwt jwt) {
		return jwt == null ? null : Long.valueOf(jwt.getSubject());
	}

	// 로그인 필수 주소에서 쓴다. 보안 설정에서 이미 막으므로 여기서 null이면 설정 실수다.
	public static Long id(Jwt jwt) {
		if (jwt == null) {
			throw new IllegalStateException("로그인 필수 주소인데 토큰이 없습니다.");
		}
		return Long.valueOf(jwt.getSubject());
	}
}
