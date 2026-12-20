package com.example.kafka.ch03;

import java.util.Properties;
import java.util.concurrent.ExecutionException;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.Producer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.ByteArraySerializer;

// 2MB 메시지를 보낸다. 인자: 토픽, max.request.size 값(생략하면 기본값 1048576)
public class LargeMessage {
    public static void main(String[] args) throws Exception {
        Properties props = new Properties();
        props.put("bootstrap.servers", "localhost:19092,localhost:19093,localhost:19094");
        props.put("key.serializer", ByteArraySerializer.class.getName());
        props.put("value.serializer", ByteArraySerializer.class.getName());
        if (args.length > 1) {
            props.put("max.request.size", args[1]);
        }
        byte[] value = new byte[2 * 1024 * 1024];
        try (Producer<byte[], byte[]> producer = new KafkaProducer<>(props)) {
            long offset = producer.send(new ProducerRecord<>(args[0], value)).get().offset();
            System.out.println("성공 offset=" + offset);
        } catch (ExecutionException e) {
            System.out.println("실패 " + e.getCause());
        }
    }
}
