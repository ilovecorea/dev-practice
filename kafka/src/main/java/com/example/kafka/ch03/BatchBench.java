package com.example.kafka.ch03;

import java.util.Arrays;
import java.util.Map;
import java.util.Properties;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.Producer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.Metric;
import org.apache.kafka.common.MetricName;
import org.apache.kafka.common.serialization.ByteArraySerializer;

// batch.size 와 linger.ms 를 바꿔 가며 처리량과 지연을 측정한다. 인자: 토픽
public class BatchBench {
    private static final int SIZE = 200; // 메시지 크기(바이트)

    public static void main(String[] args) throws Exception {
        String topic = args[0];
        System.out.println("(JVM 준비용 측정. 이 줄의 결과는 쓰지 않는다)");
        run(topic, 16384, 0, 100_000, 0);
        System.out.println("batch.size linger.ms  건/초  평균(ms)  p99(ms)  요청당 건수");
        System.out.println("[쉬지 않고 30만 건, batch.size 가 0이면 3만 건]");
        for (int batch : new int[] {0, 16384, 131072}) {
            for (int linger : new int[] {0, 20}) {
                run(topic, batch, linger, batch == 0 ? 30_000 : 300_000, 0);
            }
        }
        System.out.println("[1ms 간격으로 1만 건]");
        for (int linger : new int[] {0, 5, 20, 100}) {
            run(topic, 16384, linger, 10_000, 1);
        }
    }

    // sleepMs 가 0보다 크면 메시지 1건을 보낼 때마다 그만큼 쉰다.
    private static void run(String topic, int batch, int linger, int count, int sleepMs)
            throws Exception {
        Properties props = new Properties();
        props.put("bootstrap.servers", "localhost:19092,localhost:19093,localhost:19094");
        props.put("key.serializer", ByteArraySerializer.class.getName());
        props.put("value.serializer", ByteArraySerializer.class.getName());
        props.put("batch.size", String.valueOf(batch));
        props.put("linger.ms", String.valueOf(linger));

        byte[] value = new byte[SIZE];
        long[] latency = new long[count];
        double perRequest;
        long start;
        long elapsed;
        try (Producer<byte[], byte[]> producer = new KafkaProducer<>(props)) {
            producer.partitionsFor(topic); // 첫 연결 시간을 측정에서 뺀다
            start = System.nanoTime();
            for (int i = 0; i < count; i++) {
                int index = i;
                long sentAt = System.nanoTime();
                producer.send(new ProducerRecord<>(topic, value), (meta, e) ->
                        latency[index] = System.nanoTime() - sentAt);
                if (sleepMs > 0) {
                    Thread.sleep(sleepMs);
                }
            }
            producer.flush();
            elapsed = System.nanoTime() - start;
            perRequest = metric(producer, "records-per-request-avg");
        }
        Arrays.sort(latency);
        System.out.printf("%10d %9d %6.0f %9.1f %8.1f %12.1f%n", batch, linger,
                count / (elapsed / 1e9), Arrays.stream(latency).average().orElse(0) / 1e6,
                latency[(int) (count * 0.99)] / 1e6, perRequest);
    }

    // 생산자가 스스로 모으는 지표에서 값을 찾는다.
    private static double metric(Producer<?, ?> producer, String name) {
        for (Map.Entry<MetricName, ? extends Metric> e
                : producer.metrics().entrySet()) {
            if (e.getKey().name().equals(name)
                    && e.getKey().group().equals("producer-metrics")) {
                return (Double) e.getValue().metricValue();
            }
        }
        return Double.NaN;
    }
}
