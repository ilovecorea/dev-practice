package com.example.kafka.ch05;

import java.util.Map;
import org.apache.kafka.clients.consumer.ConsumerConfig;

// 리밸런싱에 영향을 주는 소비자 설정의 기본값을 출력한다.
public class ShowDefaults {
    public static void main(String[] args) {
        Map<String, Object> defaults = ConsumerConfig.configDef().defaultValues();
        String[] names = {"partition.assignment.strategy", "session.timeout.ms",
            "heartbeat.interval.ms", "max.poll.interval.ms", "max.poll.records",
            "group.instance.id", "group.protocol"};
        for (String name : names) {
            System.out.println(name + " = " + defaults.get(name));
        }
    }
}
