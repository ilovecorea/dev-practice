package com.example.loanapp;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

/** 수신 시스템 API를 부른다. 여신 시스템은 수신 DB에 직접 접속하지 않는다. */
@Component
public class DepositClient {

    public record Account(String accountNo, String customerNo, String productType, long balance, String status) {
    }

    /** replayed가 true이면 수신 시스템이 이미 처리한 요청이라 기록된 결과를 돌려준 것이다. */
    public record TxResult(long txId, long amount, long balanceAfter, boolean replayed) {
    }

    /** 수신 시스템이 참조 번호로 기록해 둔 처리 결과. */
    public record RequestEntry(String refNo, String reqType, String accountNo, Long txId, long amount,
                               long balanceAfter) {
    }

    public record Pledge(long pledgeId, String accountNo, String loanNo, long amount, String status) {
    }

    public record CloseResult(String accountNo, Long txId, long amount, Long pledgeId, boolean replayed) {
    }

    public record Hold(long holdId, String accountNo, String reason, String refNo, String status) {
    }

    public record CustomerAccount(String accountNo, String productType, long balance, String status,
                                  boolean pledged, Long holdId, String holdRefNo) {
    }

    record HoldRequest(String reason, String refNo) {
    }

    record WithdrawRequest(long amount, boolean partialAllowed, Long holdId, String refNo) {
    }

    record PledgeRequest(String loanNo, long amount) {
    }

    record ReleaseRequest(String loanNo) {
    }

    record CloseRequest(Long pledgeId, Long holdId, String refNo) {
    }

    record AmountRequest(long amount, String refNo) {
    }

    private final RestClient client;

    public DepositClient(RestClient.Builder builder, @Value("${deposit.base-url}") String baseUrl) {
        this.client = builder.baseUrl(baseUrl).build();
    }

    /** 계좌가 없으면 null을 돌려준다. */
    public Account findAccount(String accountNo) {
        try {
            return client.get().uri("/accounts/{no}", accountNo).retrieve().body(Account.class);
        } catch (HttpClientErrorException e) {
            if (e.getStatusCode() == HttpStatus.NOT_FOUND) {
                return null;
            }
            throw e;
        }
    }

    /** 잔액이 모자라면 잔액만큼 출금한다. 잔액이 0원이면 수신 시스템이 409를 돌려준다. */
    public TxResult withdraw(String accountNo, long amount, String refNo) {
        return client.post().uri("/accounts/{no}/withdrawals", accountNo)
                .body(new WithdrawRequest(amount, true, null, refNo))
                .retrieve().body(TxResult.class);
    }

    /** 결과 확인. 수신 시스템이 그 참조 번호로 처리한 요청이 없으면 빈 목록이다. */
    public List<RequestEntry> requests(String refNo) {
        return client.get().uri("/requests/{refNo}", refNo).retrieve()
                .body(new ParameterizedTypeReference<List<RequestEntry>>() {
                });
    }

    /** 정기예금에 질권을 설정한다. 입출금이 자유로운 예금이거나 이미 질권이 있으면 수신 시스템이 409를 돌려준다. */
    public Pledge createPledge(String accountNo, String loanNo, long amount) {
        return client.post().uri("/accounts/{no}/pledges", accountNo)
                .body(new PledgeRequest(loanNo, amount))
                .retrieve().body(Pledge.class);
    }

    public Pledge releasePledge(long pledgeId, String loanNo) {
        return client.post().uri("/pledges/{id}/release", pledgeId)
                .body(new ReleaseRequest(loanNo))
                .retrieve().body(Pledge.class);
    }

    /** 질권자로서 담보 예금을 해지하고 해지 금액을 받는다. */
    public CloseResult closeAsPledgee(String accountNo, long pledgeId, String refNo) {
        return client.post().uri("/accounts/{no}/close", accountNo)
                .body(new CloseRequest(pledgeId, null, refNo))
                .retrieve().body(CloseResult.class);
    }

    public TxResult deposit(String accountNo, long amount, String refNo) {
        return client.post().uri("/accounts/{no}/deposits", accountNo)
                .body(new AmountRequest(amount, refNo))
                .retrieve().body(TxResult.class);
    }

    public List<CustomerAccount> customerAccounts(String customerNo) {
        return client.get().uri("/customers/{no}/accounts", customerNo).retrieve()
                .body(new ParameterizedTypeReference<List<CustomerAccount>>() {
                });
    }

    /** 상계에 앞서 예금을 지급정지한다. 질권이 설정된 예금이면 수신 시스템이 409(PLEDGED)를 돌려준다. */
    public Hold hold(String accountNo, String refNo) {
        return client.post().uri("/accounts/{no}/holds", accountNo)
                .body(new HoldRequest("SETOFF", refNo))
                .retrieve().body(Hold.class);
    }

    public Hold releaseHold(long holdId) {
        return client.post().uri("/holds/{id}/release", holdId).retrieve().body(Hold.class);
    }

    /** 지급정지한 예금에서 상계할 금액만큼 출금한다. 지급정지 번호가 맞아야 수신 시스템이 지급한다. */
    public TxResult withdrawHeld(String accountNo, long amount, long holdId, String refNo) {
        return client.post().uri("/accounts/{no}/withdrawals", accountNo)
                .body(new WithdrawRequest(amount, true, holdId, refNo))
                .retrieve().body(TxResult.class);
    }

    /** 지급정지한 정기예금을 해지하고 해지 금액을 받는다. */
    public CloseResult closeHeld(String accountNo, long holdId, String refNo) {
        return client.post().uri("/accounts/{no}/close", accountNo)
                .body(new CloseRequest(null, holdId, refNo))
                .retrieve().body(CloseResult.class);
    }

    /** 수신 시스템의 마감 작업 상태. */
    public List<ClosingJobs.Job> closingJobs(LocalDate date) {
        return client.get().uri("/closing/jobs?date={date}", date).retrieve()
                .body(new ParameterizedTypeReference<List<ClosingJobs.Job>>() {
                });
    }

    public record Withdrawal(String refNo, long txId, long amount) {
    }

    /** 수신 시스템이 그 영업일에 확정한 자동이체 출금. 잔액 확정 전이면 수신 시스템이 409를 돌려준다. */
    public List<Withdrawal> closedWithdrawals(LocalDate date) {
        return client.get().uri("/closing/withdrawals?date={date}", date).retrieve()
                .body(new ParameterizedTypeReference<List<Withdrawal>>() {
                });
    }
}
