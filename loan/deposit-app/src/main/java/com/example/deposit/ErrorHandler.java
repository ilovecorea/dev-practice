package com.example.deposit;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** 업무 오류를 응답으로 바꾼다. 대상이 없으면 404, 그 밖의 업무 오류는 409다. */
@RestControllerAdvice
public class ErrorHandler {

    @ExceptionHandler(AccountException.class)
    public ResponseEntity<Map<String, String>> handle(AccountException e) {
        HttpStatus status = e.code().endsWith("_NOT_FOUND") ? HttpStatus.NOT_FOUND : HttpStatus.CONFLICT;
        return ResponseEntity.status(status).body(Map.of("code", e.code(), "message", e.getMessage()));
    }
}
