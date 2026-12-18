package com.example.inner.channel;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** 인터넷뱅킹 채널 역할의 앱. 화면에 보여 줄 값을 조립하고, 입력 형식을 확인한 뒤 MCI로 거래를 보낸다. */
@SpringBootApplication
public class ChannelApplication {
    public static void main(String[] args) {
        SpringApplication.run(ChannelApplication.class, args);
    }
}
