package com.example.camel.ch07;

import java.util.Properties;

import org.apache.camel.CamelContext;
import org.apache.camel.component.kafka.KafkaConfiguration;
import org.apache.camel.component.kafka.KafkaEndpoint;
import org.apache.camel.impl.DefaultCamelContext;
import org.apache.kafka.common.utils.AppInfoParser;

// 옵션을 적지 않았을 때 Camel이 Kafka 클라이언트에 넘기는 값을 출력한다. 브로커가 없어도 된다.
public class ConfigCheck {

    public static void main(String[] args) throws Exception {
        CamelContext context = new DefaultCamelContext();
        KafkaEndpoint endpoint = context.getEndpoint(
                "kafka:camel-order?brokers=localhost:9092", KafkaEndpoint.class);
        KafkaConfiguration conf = endpoint.getConfiguration();

        System.out.println("camel         = " + context.getVersion());
        System.out.println("kafka-clients = " + AppInfoParser.getVersion());
        print("[생산자]", conf.createProducerProperties(), "acks", "retries", "enable.idempotence");
        print("[소비자]", conf.createConsumerProperties(), "enable.auto.commit",
                "auto.commit.interval.ms", "auto.offset.reset", "session.timeout.ms");
        context.close();
    }

    static void print(String title, Properties props, String... keys) {
        System.out.println(title);
        for (String key : keys) {
            System.out.println("  " + key + " = " + props.get(key));
        }
    }
}
