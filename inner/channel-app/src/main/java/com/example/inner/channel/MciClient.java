package com.example.inner.channel;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/** 공통 헤더를 붙여 MCI로 거래를 보낸다. 채널 구분 코드는 이 앱이 정하고, 사용자가 바꿀 수 없다. */
@Component
public class MciClient {

    private static final Logger log = LoggerFactory.getLogger(MciClient.class);
    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private final RestClient client;
    private final String channel;

    public MciClient(@Value("${inner.mci-url}") String mciUrl, @Value("${inner.channel}") String channel) {
        this.client = RestClient.builder().baseUrl(mciUrl).build();
        this.channel = channel;
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> send(String txCode, String userId, Map<String, Object> body) {
        // 거래 고유번호: 채널 코드 + 요청 시각 + 난수. 같은 요청을 다시 보낼 때는 같은 번호를 써야 이중 처리를 막을 수 있다.
        String guid = channel + LocalDateTime.now().format(TS) + String.format("%06d", ThreadLocalRandom.current().nextInt(1_000_000));
        Map<String, Object> header = new LinkedHashMap<>();
        header.put("txCode", txCode);
        header.put("channel", channel);
        header.put("guid", guid);
        header.put("userId", userId);
        long start = System.nanoTime();
        Map<String, Object> res = client.post().body(Map.of("header", header, "body", body)).retrieve().body(Map.class);
        log.info("CH guid={} user={} tx={} result={} {}ms", guid, userId, txCode, res == null ? "-" : res.get("resultCode"),
                (System.nanoTime() - start) / 1_000_000);
        return res;
    }
}
