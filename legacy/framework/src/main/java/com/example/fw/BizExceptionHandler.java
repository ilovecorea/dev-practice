package com.example.fw;

import java.util.HashMap;
import java.util.Map;

import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** 업무 오류를 응답 코드와 메시지로 바꾼다. 전환 전 TxController 의 catch 블록을 옮겼다. */
@RestControllerAdvice
public class BizExceptionHandler {

    @ExceptionHandler(value = BizException.class, produces = "application/json;charset=UTF-8")
    public Map<String, Object> handle(BizException e) {
        Map<String, Object> out = new HashMap<>();
        out.put("rspCd", e.getCode());
        out.put("rspMsg", e.getMessage());
        return out;
    }
}
