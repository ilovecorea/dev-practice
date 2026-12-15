package com.example.deposit;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/** 여신 시스템의 마감 작업 상태를 조회한다. */
@Component
public class LoanClient {

    private final RestClient client;

    public LoanClient(RestClient.Builder builder, @Value("${loan.base-url}") String baseUrl) {
        this.client = builder.baseUrl(baseUrl).build();
    }

    public List<ClosingJobs.Job> closingJobs(LocalDate date) {
        return client.get().uri("/closing/jobs?date={date}", date).retrieve()
                .body(new ParameterizedTypeReference<List<ClosingJobs.Job>>() {
                });
    }
}
