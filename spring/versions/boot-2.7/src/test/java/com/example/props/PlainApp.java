package com.example.props;

import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;

// 2.7 에서는 ClassProperties 가 시작 실패를 일으키므로, 프로필 실습은 ClassProperties 없이 실행한다.
@SpringBootConfiguration
@EnableAutoConfiguration
public class PlainApp {
}
