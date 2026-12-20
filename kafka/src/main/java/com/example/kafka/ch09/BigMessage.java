package com.example.kafka.ch09;

import java.time.Duration;
import java.util.Arrays;
import java.util.Collections;
import java.util.Properties;
import java.util.concurrent.ExecutionException;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.serialization.ByteArrayDeserializer;
import org.apache.kafka.common.serialization.ByteArraySerializer;

// 2MB 메시지를 보내고 읽는다. 인자: max.request.size, compression.type
public class BigMessage {

    private static final String TOPIC = "ch09-big";

    public static void main(String[] args) throws Exception {
        Properties props = new Properties();
        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, "localhost:49092");
        props.put(ProducerConfig.MAX_REQUEST_SIZE_CONFIG, args[0]);
        props.put(ProducerConfig.COMPRESSION_TYPE_CONFIG, args[1]);
        byte[] value = new byte[2 * 1024 * 1024];
        Arrays.fill(value, (byte) 'A');         // 같은 글자만 있어 압축이 잘 된다
        long offset;
        try (KafkaProducer<byte[], byte[]> producer = new KafkaProducer<>(
                props, new ByteArraySerializer(), new ByteArraySerializer())) {
            offset = producer.send(new ProducerRecord<>(TOPIC, value)).get().offset();
        } catch (ExecutionException e) {
            System.out.println("보내기 실패: " + e.getCause());
            return;
        }
        System.out.println("보내기 성공, 오프셋 " + offset);
        receive(offset);
    }

    static void receive(long offset) {
        Properties props = new Properties();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, "localhost:49092");
        // 메시지보다 작게 둔다. 기본값은 파티션마다 1MB, 요청마다 50MB 다
        props.put(ConsumerConfig.MAX_PARTITION_FETCH_BYTES_CONFIG, "1000");
        props.put(ConsumerConfig.FETCH_MAX_BYTES_CONFIG, "1000");
        TopicPartition tp = new TopicPartition(TOPIC, 0);
        try (KafkaConsumer<byte[], byte[]> consumer = new KafkaConsumer<>(
                props, new ByteArrayDeserializer(), new ByteArrayDeserializer())) {
            consumer.assign(Collections.singletonList(tp));
            consumer.seek(tp, offset);
            for (ConsumerRecord<byte[], byte[]> r : consumer.poll(Duration.ofSeconds(5))) {
                System.out.println("읽기 성공, " + r.value().length + "바이트");
            }
        }
    }
}
