package com.example.core.batch;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.ExitCodeGenerator;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.example.core")
public class BatchApplication implements CommandLineRunner, ExitCodeGenerator {

    private final DailyBalanceJob job;
    private final String bizDate;
    private final int parts;
    private final int chunk;
    private final String failAt;
    private int exitCode;

    public BatchApplication(DailyBalanceJob job, @Value("${biz-date}") String bizDate,
                            @Value("${parts:1}") int parts, @Value("${chunk:1000}") int chunk,
                            @Value("${fail-at:}") String failAt) {
        this.job = job;
        this.bizDate = bizDate;
        this.parts = parts;
        this.chunk = chunk;
        this.failAt = failAt;
    }

    public static void main(String[] args) {
        System.exit(SpringApplication.exit(SpringApplication.run(BatchApplication.class, args)));
    }

    @Override
    public void run(String... args) throws Exception {
        long start = System.nanoTime();
        boolean ok = job.run(bizDate, parts, chunk, failAt);
        System.out.printf("일말 잔액 배치 %s: 영업일 %s, 파트 %d, 커밋 단위 %d건, %dms%n",
                ok ? "완료" : "실패", bizDate, parts, chunk, (System.nanoTime() - start) / 1_000_000);
        exitCode = ok ? 0 : 1;
    }

    @Override
    public int getExitCode() {
        return exitCode;
    }
}
