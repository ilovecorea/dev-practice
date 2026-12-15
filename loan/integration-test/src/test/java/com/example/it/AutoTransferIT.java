package com.example.it;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.example.loan.RepayMethod;

import tools.jackson.databind.JsonNode;

/** 2편 대출 이자 자동이체. 여신 앱이 수신 앱의 계좌 조회, 출금 API를 호출한다. */
class AutoTransferIT {

    private static final LocalDate LOAN_DATE = LocalDate.of(2027, 5, 10);

    @Test
    @DisplayName("잔액이 충분하면 회차 원리금을 출금해 PAID로 충당하고, 상환 내역에 수신 거래 번호를 남긴다")
    void paid() {
        Fixtures.customer("C810000001", "자동이체가", "800101-9100011");
        String account = Fixtures.account("C810000001", "DEMAND", 2_000_000);
        String loan = Fixtures.loan("C810000001", RepayMethod.EQUAL_PAYMENT, 12_000_000, 12, LOAN_DATE);
        assertThat(Fixtures.registerRepayAccount(loan, account).status()).isEqualTo(200);

        long payment = Fixtures.payment(loan, 1);
        JsonNode r = Fixtures.autoTransfer(Fixtures.dueDate(loan, 1), loan).body().get(0);

        assertThat(r.get("status").asString()).isEqualTo("PAID");
        assertThat(r.get("withdrawn").asLong()).isEqualTo(payment);
        assertThat(Fixtures.balance(account)).isEqualTo(2_000_000 - payment);
        // 여신 상환 내역의 수신 거래 번호가 수신 거래 내역의 번호와 같아야 대사할 수 있다.
        long repayTx = LoanSystems.db("loan", "loan123")
                .sql("SELECT deposit_tx_id FROM loan_repayment WHERE loan_no = ? AND seq = 1")
                .param(loan).query(Long.class).single();
        long depositTx = LoanSystems.db("deposit", "deposit123")
                .sql("SELECT tx_id FROM deposit_tx WHERE ref_no = ? AND tx_type = 'WITHDRAW'")
                .param(r.get("refNo").asString()).query(Long.class).single();
        assertThat(repayTx).isEqualTo(depositTx);
    }

    @Test
    @DisplayName("잔액이 모자라면 잔액만큼 출금해 PARTIAL로 충당한다")
    void partial() {
        Fixtures.customer("C810000002", "부분출금", "800101-9100022");
        String account = Fixtures.account("C810000002", "DEMAND", 300_000);
        String loan = Fixtures.loan("C810000002", RepayMethod.EQUAL_PAYMENT, 12_000_000, 12, LOAN_DATE);
        Fixtures.registerRepayAccount(loan, account);

        JsonNode r = Fixtures.autoTransfer(Fixtures.dueDate(loan, 1), loan).body().get(0);

        assertThat(r.get("status").asString()).isEqualTo("PARTIAL");
        assertThat(r.get("withdrawn").asLong()).isEqualTo(300_000);
        assertThat(Fixtures.balance(account)).isZero();
    }

    @Test
    @DisplayName("잔액이 0원이면 수신 앱이 INSUFFICIENT_BALANCE로 거절하고 회차는 FAILED로 남는다")
    void insufficient() {
        Fixtures.customer("C810000003", "잔액부족", "800101-9100033");
        String account = Fixtures.account("C810000003", "DEMAND", 0);
        String loan = Fixtures.loan("C810000003", RepayMethod.EQUAL_PAYMENT, 12_000_000, 12, LOAN_DATE);
        Fixtures.registerRepayAccount(loan, account);

        JsonNode r = Fixtures.autoTransfer(Fixtures.dueDate(loan, 1), loan).body().get(0);

        assertThat(r.get("status").asString()).isEqualTo("FAILED");
        assertThat(r.get("message").asString()).contains("INSUFFICIENT_BALANCE");
    }

    @Test
    @DisplayName("수신 앱에 없는 계좌는 상환 계좌로 등록하지 않는다(400, 계좌 없음)")
    void unknownAccount() {
        Fixtures.customer("C810000004", "계좌없음", "800101-9100044");
        String loan = Fixtures.loan("C810000004", RepayMethod.EQUAL_PAYMENT, 12_000_000, 12, LOAN_DATE);

        LoanSystems.Response res = Fixtures.registerRepayAccount(loan, "D999999999");

        // 실패하면 응답 본문을 함께 출력해, 여신 앱이 어떤 이유로 거절했는지 바로 알 수 있게 한다.
        assertThat(res.status()).as("응답 본문 %s", res.body()).isEqualTo(400);
        assertThat(res.body().get("message").asString()).isEqualTo("계좌 없음: D999999999");
    }
}
