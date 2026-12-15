package com.example.customer;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/** 병합한 고객 번호를 수신 시스템과 여신 시스템에 반영한다. */
@Component
public class SystemClient {

    public record MergeRequest(String toNo, long mergeId) {
    }

    public record MergeResult(String fromNo, String toNo, long mergeId, int changed) {
    }

    private final RestClient deposit;
    private final RestClient loan;

    public SystemClient(RestClient.Builder builder, @Value("${deposit.base-url}") String depositUrl,
                        @Value("${loan.base-url}") String loanUrl) {
        this.deposit = builder.clone().baseUrl(depositUrl).build();
        this.loan = builder.clone().baseUrl(loanUrl).build();
    }

    public MergeResult mergeDeposit(String fromNo, String toNo, long mergeId) {
        return call(deposit, fromNo, toNo, mergeId);
    }

    public MergeResult mergeLoan(String fromNo, String toNo, long mergeId) {
        return call(loan, fromNo, toNo, mergeId);
    }

    private static MergeResult call(RestClient client, String fromNo, String toNo, long mergeId) {
        return client.post().uri("/customers/{no}/merge", fromNo)
                .body(new MergeRequest(toNo, mergeId))
                .retrieve().body(MergeResult.class);
    }
}
