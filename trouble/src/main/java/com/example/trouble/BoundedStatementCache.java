package com.example.trouble;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.stereotype.Component;

// 최근 100건만 남기는 캐시. 101번째를 넣으면 가장 오래된 항목을 지운다.
@Component
public class BoundedStatementCache {
    private static final int MAX_ENTRIES = 100;

    private final Map<String, StatementCache.Statement> cache = Collections.synchronizedMap(
            new LinkedHashMap<>(16, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, StatementCache.Statement> eldest) {
                    return size() > MAX_ENTRIES;
                }
            });

    public void put(String key, StatementCache.Statement statement) {
        cache.put(key, statement);
    }

    public int size() {
        return cache.size();
    }
}
