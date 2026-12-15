package com.example.deposit;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** 수신 마감 작업 실행과 상태 조회 API. */
@RestController
public class ClosingController {

    private final ClosingService closing;
    private final ClosingJobs jobs;

    public ClosingController(ClosingService closing, ClosingJobs jobs) {
        this.closing = closing;
        this.jobs = jobs;
    }

    @PostMapping("/closing/jobs/{jobId}")
    public ClosingJobs.Job run(@PathVariable String jobId,
                               @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return closing.run(jobId, date);
    }

    @GetMapping("/closing/jobs")
    public List<ClosingJobs.Job> list(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return jobs.list(date);
    }

    @GetMapping("/closing/withdrawals")
    public List<ClosingService.Withdrawal> withdrawals(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return closing.withdrawals(date);
    }

    @ExceptionHandler(ClosingException.class)
    public ResponseEntity<Map<String, String>> handle(ClosingException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("code", e.code(), "message", e.getMessage()));
    }
}
