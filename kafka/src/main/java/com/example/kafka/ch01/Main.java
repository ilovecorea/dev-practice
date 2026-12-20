package com.example.kafka.ch01;

import org.apache.kafka.common.utils.AppInfoParser;

// 실행에 쓰는 JDK와 Kafka 클라이언트의 버전을 확인한다.
public class Main {
    public static void main(String[] args) {
        System.out.println("java          = " + System.getProperty("java.version"));
        System.out.println("kafka-clients = " + AppInfoParser.getVersion());
    }
}
