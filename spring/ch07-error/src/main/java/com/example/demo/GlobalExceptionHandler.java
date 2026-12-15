package com.example.demo;

import java.net.URI;
import java.util.List;

import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

// 7편 "예외 처리기 만들기": ResponseEntityExceptionHandler 를 상속해 Spring MVC 자체 예외도 ProblemDetail 로 응답한다.
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

	// 업무 예외: 404 와 type, title, memberId 확장 필드
	@ExceptionHandler(MemberNotFoundException.class)
	public ProblemDetail handleMemberNotFound(MemberNotFoundException ex) {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
		problem.setType(URI.create("https://example.com/problems/member-not-found"));
		problem.setTitle("회원 없음");
		problem.setProperty("memberId", ex.getId());
		return problem;
	}

	// 요청 본문 검증 실패(@Valid @RequestBody): 필드별 오류 목록을 errors 에 넣는다.
	// title, detail 은 messages.properties 의 문구로 바뀐다.
	@Override
	protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
			HttpHeaders headers, HttpStatusCode status, WebRequest request) {
		List<InvalidField> errors = ex.getBindingResult().getFieldErrors().stream()
			.map(error -> new InvalidField(error.getField(), error.getDefaultMessage()))
			.toList();
		ProblemDetail problem = ex.updateAndGetBody(getMessageSource(), LocaleContextHolder.getLocale());
		problem.setProperty("errors", errors);
		return handleExceptionInternal(ex, problem, headers, status, request);
	}

	// 경로 변수, 요청 파라미터 검증 실패(메서드 검증): 4.2.0 에서는 메시지 파일로 detail 이 바뀌지 않아 코드에서 넣는다.
	@Override
	protected ResponseEntity<Object> handleHandlerMethodValidationException(HandlerMethodValidationException ex,
			HttpHeaders headers, HttpStatusCode status, WebRequest request) {
		List<InvalidField> errors = ex.getParameterValidationResults().stream()
			.flatMap(result -> result.getResolvableErrors().stream()
				.map(error -> new InvalidField(
						result.getMethodParameter().getParameterName(), error.getDefaultMessage())))
			.toList();
		ProblemDetail problem = ex.getBody();
		problem.setDetail("요청 경로나 파라미터의 값이 올바르지 않습니다.");
		problem.setProperty("errors", errors);
		return handleExceptionInternal(ex, problem, headers, status, request);
	}
}
