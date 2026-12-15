package com.example.plain;

import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.Import;

import com.example.demo.MemberController;

// GlobalExceptionHandler 를 넣기 전 단계를 확인하는 애플리케이션.
// 컴포넌트 스캔 없이 컨트롤러만 가져오므로 예외 처리기가 등록되지 않는다.
@SpringBootConfiguration
@EnableAutoConfiguration
@Import(MemberController.class)
public class PlainApp {
}
