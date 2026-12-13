package com.example.bank;

import java.time.LocalDate;
import java.util.Map;
import org.apache.commons.text.StringSubstitutor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// 9편 실습용: 안내 문구의 변수(${...})를 Apache Commons Text로 채운다.
@RestController
public class NoticeController {
    private static final String TEMPLATE = "${name} 고객님, ${date} 기준 점검 안내입니다.";

    @GetMapping("/notice")
    public String notice(@RequestParam String name) {
        // 9편 조치: 템플릿은 코드에 고정하고, 고객 이름은 변수의 값으로만 넘긴다.
        // 기본 lookup(env, sys, file 등)을 쓰지 않도록 Map만 넘기고, 값 안의 ${...}는 다시 채우지 않는다.
        StringSubstitutor sub = new StringSubstitutor(Map.of("name", name, "date", LocalDate.now().toString()));
        sub.setDisableSubstitutionInValues(true);
        return sub.replace(TEMPLATE);
    }
}
