package com.example.deposit.common;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * 모든 예외를 오류 응답으로 바꾸는 유일한 곳.
 * 없는 주소, 지원하지 않는 메서드 같은 요청 오류는 상위 클래스가 원래 상태 코드(404, 405 등)로 응답한다.
 */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(BizException.class)
    public ResponseEntity<ErrorResponse> handleBiz(BizException e) {
        ErrorCode ec = e.errorCode();
        log.warn("업무 오류 {}", ec.code());
        return toResponse(ec);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleSystem(Exception e) {
        log.error("시스템 오류 {}", ErrorCode.SYSTEM_ERROR.code(), e);
        return toResponse(ErrorCode.SYSTEM_ERROR);
    }

    private ResponseEntity<ErrorResponse> toResponse(ErrorCode ec) {
        return ResponseEntity.status(ec.httpStatus())
                .body(new ErrorResponse(ec.code(), ec.message(), MDC.get(TraceIdFilter.TRACE_ID)));
    }
}
