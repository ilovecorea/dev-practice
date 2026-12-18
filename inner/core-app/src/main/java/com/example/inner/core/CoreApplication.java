package com.example.inner.core;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

/** 계정계 역할의 앱. 거래 요청을 받아 원장을 읽고 바꾼다. */
@SpringBootApplication
@EnableCaching
public class CoreApplication {
    public static void main(String[] args) {
        SpringApplication.run(CoreApplication.class, args);
    }
}
