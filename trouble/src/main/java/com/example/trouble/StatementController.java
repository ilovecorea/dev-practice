package com.example.trouble;

import java.util.Map;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class StatementController {
    private final StatementCache statementCache;
    private final BoundedStatementCache boundedCache;

    public StatementController(StatementCache statementCache, BoundedStatementCache boundedCache) {
        this.statementCache = statementCache;
        this.boundedCache = boundedCache;
    }

    // 거래내역서(200KB)를 만들어 캐시에 넣는다. 요청마다 새 키를 쓰므로 캐시가 계속 커진다.
    @GetMapping("/api/statements/{account}")
    public Map<String, Object> statement(@PathVariable String account) {
        String requestId = UUID.randomUUID().toString();
        byte[] document = new byte[200 * 1024];
        statementCache.put(account + ":" + requestId, new StatementCache.Statement(account, requestId, document));
        return Map.of("account", account, "size", document.length, "cached", statementCache.size());
    }

    // 크기를 제한한 캐시를 쓰는 API
    @GetMapping("/api/statements-bounded/{account}")
    public Map<String, Object> boundedStatement(@PathVariable String account) {
        String requestId = UUID.randomUUID().toString();
        byte[] document = new byte[200 * 1024];
        boundedCache.put(account + ":" + requestId, new StatementCache.Statement(account, requestId, document));
        return Map.of("account", account, "size", document.length, "cached", boundedCache.size());
    }
}
