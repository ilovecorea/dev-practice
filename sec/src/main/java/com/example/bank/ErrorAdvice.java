package com.example.bank;

import java.util.Map;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

// 7편 조치: 예외를 한곳에서 처리해, 사용자에게는 미리 정한 메시지만 보낸다.
@RestControllerAdvice
public class ErrorAdvice {
    private static final Logger log = LoggerFactory.getLogger(ErrorAdvice.class);

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handle(Exception e) {
        // 상태 코드가 정해진 예외(직접 던진 ResponseStatusException, 필수 값 누락, 없는 주소 등)는
        // 그 상태 코드와 미리 정한 메시지를 보낸다.
        if (e instanceof ErrorResponse er) {
            int status = er.getStatusCode().value();
            String message = e instanceof ResponseStatusException rse && rse.getReason() != null
                    ? rse.getReason() : defaultMessage(status);
            return ResponseEntity.status(status).body(Map.of("status", status, "message", message));
        }
        // 예상하지 못한 예외는 오류 번호를 만들어, 자세한 내용은 서버 로그에만 남긴다.
        String errorId = UUID.randomUUID().toString().substring(0, 8);
        log.error("처리하지 못한 예외 errorId={}", errorId, e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                "status", 500,
                "message", "요청을 처리하지 못했습니다. 고객센터에 오류 번호를 알려 주세요.",
                "errorId", errorId));
    }

    private static String defaultMessage(int status) {
        return switch (status) {
            case 400 -> "요청 값이 올바르지 않습니다.";
            case 404 -> "요청한 주소가 없습니다.";
            case 405 -> "허용하지 않는 요청 방식입니다.";
            default -> "요청을 처리할 수 없습니다.";
        };
    }
}
