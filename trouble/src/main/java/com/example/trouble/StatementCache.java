package com.example.trouble;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

// 거래내역서를 다시 만들지 않으려고 넣어 두는 캐시. 꺼낸 뒤에도 지우지 않고, 크기 제한도 없다.
@Component
public class StatementCache {
    private final Map<String, Statement> cache = new ConcurrentHashMap<>();

    public void put(String key, Statement statement) {
        cache.put(key, statement);
    }

    public int size() {
        return cache.size();
    }

    public record Statement(String account, String requestId, byte[] document) {
    }
}
