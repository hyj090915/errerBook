package com.errerbook.errerbookbackend.global.exception;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// 예외 응답 변환만 확인하므로 보안 필터는 끈다. 인증 응답은 JwtAuthenticationTests에서 확인
@WebMvcTest(GlobalExceptionHandlerTests.ThrowingController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandlerTests.ThrowingController.class)
class GlobalExceptionHandlerTests {

	@Autowired
	private MockMvcTester mvc;

	@Test
	void businessExceptionUsesErrorCode() {
		MvcTestResult result = mvc.get().uri("/test/business").exchange();

		assertError(result, HttpStatus.NOT_FOUND, "CARD_NOT_FOUND", "카드를 찾을 수 없습니다.");
	}

	@Test
	void businessExceptionCanOverrideMessage() {
		MvcTestResult result = mvc.get().uri("/test/business-message").exchange();

		assertError(result, HttpStatus.FORBIDDEN, "NOT_AUTHOR", "다른 사람의 카드입니다.");
	}

	@Test
	void wrongParameterTypeIsBadRequest() {
		MvcTestResult result = mvc.get().uri("/test/number").param("value", "abc").exchange();

		assertError(result, HttpStatus.BAD_REQUEST, "INVALID_INPUT", ErrorCode.INVALID_INPUT.getMessage());
	}

	@Test
	void brokenJsonIsBadRequest() {
		MvcTestResult result = mvc.post().uri("/test/json")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"content\": ")
				.exchange();

		assertError(result, HttpStatus.BAD_REQUEST, "INVALID_INPUT", ErrorCode.INVALID_INPUT.getMessage());
	}

	@Test
	void unknownPathIsNotFound() {
		MvcTestResult result = mvc.get().uri("/test/nothing-here").exchange();

		assertError(result, HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND", ErrorCode.RESOURCE_NOT_FOUND.getMessage());
	}

	@Test
	void unsupportedMethodIsMethodNotAllowed() {
		MvcTestResult result = mvc.post().uri("/test/business").exchange();

		assertError(result, HttpStatus.METHOD_NOT_ALLOWED, "METHOD_NOT_ALLOWED",
				ErrorCode.METHOD_NOT_ALLOWED.getMessage());
	}

	@Test
	void unexpectedExceptionHidesInternalMessage() {
		MvcTestResult result = mvc.get().uri("/test/unexpected").exchange();

		assertError(result, HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR", ErrorCode.INTERNAL_ERROR.getMessage());
		assertThat(result).bodyText().doesNotContain("db password");
	}

	private void assertError(MvcTestResult result, HttpStatus status, String code, String message) {
		assertThat(result).hasStatus(status);
		assertThat(result).bodyJson().extractingPath("$.status").isEqualTo(status.value());
		assertThat(result).bodyJson().extractingPath("$.code").isEqualTo(code);
		assertThat(result).bodyJson().extractingPath("$.message").isEqualTo(message);
	}

	// 예외 상황을 만들기 위한 테스트 전용 컨트롤러
	@RestController
	static class ThrowingController {

		@GetMapping("/test/business")
		void business() {
			throw new BusinessException(ErrorCode.CARD_NOT_FOUND);
		}

		@GetMapping("/test/business-message")
		void businessMessage() {
			throw new BusinessException(ErrorCode.NOT_AUTHOR, "다른 사람의 카드입니다.");
		}

		@GetMapping("/test/number")
		int number(@RequestParam int value) {
			return value;
		}

		@PostMapping("/test/json")
		Payload json(@RequestBody Payload payload) {
			return payload;
		}

		@GetMapping("/test/unexpected")
		void unexpected() {
			throw new IllegalStateException("db password leaked");
		}

		record Payload(String content) {
		}
	}
}
