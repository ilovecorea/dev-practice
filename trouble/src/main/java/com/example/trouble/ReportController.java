package com.example.trouble;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ReportController {
    private final Deque<byte[]> recentReports = new ArrayDeque<>();
    private final int keep;

    // 최근 보고서를 몇 건 남길지 정한다. 기본 300건(약 60MB)이 늘 힙에 살아 있다.
    public ReportController(@Value("${trouble.report.keep:300}") int keep) {
        this.keep = keep;
    }

    // 보고서를 만들 때마다 64KB짜리 작업 버퍼 16개(1MB)를 쓰고 버린다. 결과(200KB)는 최근 목록에 남긴다.
    @GetMapping("/api/daily-reports/{branch}")
    public Map<String, Object> report(@PathVariable String branch) {
        for (int i = 0; i < 16; i++) {
            byte[] work = new byte[64 * 1024];
            work[work.length - 1] = 1;
        }
        byte[] report = new byte[200 * 1024];
        synchronized (recentReports) {
            recentReports.addLast(report);
            if (recentReports.size() > keep) {
                recentReports.removeFirst();
            }
            return Map.of("branch", branch, "kept", recentReports.size());
        }
    }
}
