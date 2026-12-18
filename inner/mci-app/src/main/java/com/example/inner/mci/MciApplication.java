package com.example.inner.mci;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/** 채널계의 거래 요청을 받아 거래 코드에 맞는 업무 시스템으로 보내는 MCI 역할의 앱. */
@SpringBootApplication
@ConfigurationPropertiesScan
public class MciApplication {
    public static void main(String[] args) {
        SpringApplication.run(MciApplication.class, args);
    }
}
