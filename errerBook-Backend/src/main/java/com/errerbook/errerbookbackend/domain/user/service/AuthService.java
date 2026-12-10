package com.errerbook.errerbookbackend.domain.user.service;

import java.util.Locale;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.errerbook.errerbookbackend.domain.user.dto.request.LoginRequest;
import com.errerbook.errerbookbackend.domain.user.dto.request.SignupRequest;
import com.errerbook.errerbookbackend.domain.user.dto.response.LoginResponse;
import com.errerbook.errerbookbackend.domain.user.dto.response.NicknameCheckResponse;
import com.errerbook.errerbookbackend.domain.user.entity.User;
import com.errerbook.errerbookbackend.domain.user.repository.UserRepository;
import com.errerbook.errerbookbackend.global.exception.BusinessException;
import com.errerbook.errerbookbackend.global.exception.ErrorCode;
import com.errerbook.errerbookbackend.global.security.JwtTokenProvider;

@Service
@Transactional(readOnly = true)
public class AuthService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final JwtTokenProvider jwtTokenProvider;

	// 없는 이메일일 때도 비밀번호 비교를 한 번 해서, 응답 시간으로 가입 여부를 알 수 없게 한다.
	private final String dummyPasswordHash;

	public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder,
			JwtTokenProvider jwtTokenProvider) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.jwtTokenProvider = jwtTokenProvider;
		this.dummyPasswordHash = passwordEncoder.encode("dummy-password-for-timing");
	}

	// 이메일은 대소문자 구분 없이 한 계정만 가입되도록 소문자로 저장한다.
	@Transactional
	public void signup(SignupRequest request) {
		String email = request.email().trim().toLowerCase(Locale.ROOT);
		String nickname = request.nickname().trim();

		if (userRepository.existsByEmail(email)) {
			throw new BusinessException(ErrorCode.DUPLICATE_EMAIL);
		}
		if (userRepository.existsByNickname(nickname)) {
			throw new BusinessException(ErrorCode.DUPLICATE_NICKNAME);
		}

		try {
			userRepository.saveAndFlush(new User(email, passwordEncoder.encode(request.password()), nickname));
		} catch (DataIntegrityViolationException e) {
			// 위 확인과 저장 사이에 같은 값으로 먼저 가입한 경우
			throw new BusinessException(
					userRepository.existsByEmail(email) ? ErrorCode.DUPLICATE_EMAIL : ErrorCode.DUPLICATE_NICKNAME);
		}
	}

	// 가입 전 닉네임 사용 가능 여부. 회원가입과 같은 규칙(앞뒤 공백 제거, 2~20자)으로 본다.
	public NicknameCheckResponse checkNickname(String rawNickname) {
		String nickname = rawNickname.trim();
		if (nickname.isEmpty()) {
			throw new BusinessException(ErrorCode.INVALID_INPUT, "닉네임을 입력해 주세요.");
		}
		if (nickname.length() < 2 || nickname.length() > 20) {
			throw new BusinessException(ErrorCode.INVALID_INPUT, "닉네임은 2자 이상 20자 이하로 입력해 주세요.");
		}
		return new NicknameCheckResponse(!userRepository.existsByNickname(nickname));
	}

	// 이메일과 비밀번호 중 무엇이 틀렸는지는 알려 주지 않는다.
	public LoginResponse login(LoginRequest request) {
		String email = request.email().trim().toLowerCase(Locale.ROOT);
		User user = userRepository.findByEmail(email).orElse(null);

		String hash = user != null ? user.getPasswordHash() : dummyPasswordHash;
		boolean matches = passwordEncoder.matches(request.password(), hash);
		if (user == null || !matches) {
			throw new BusinessException(ErrorCode.LOGIN_FAILED);
		}
		return new LoginResponse(jwtTokenProvider.issue(user.getId()));
	}
}
