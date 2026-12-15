package com.example.it;

import static com.example.it.LoanSystems.DEPOSIT;
import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.example.loan.RepayMethod;

import tools.jackson.databind.JsonNode;

/** 6편 시간 초과 뒤 결과 확인. 출금은 처리됐지만 응답을 받지 못한 요청을 다음 실행에서 확인해 충당한다. */
class TimeoutRecoveryIT {

    @AfterEach
    void resetDelay() {
        LoanSystems.post(DEPOSIT + "/test/delay?ms=0", null);
    }

    @Test
    @DisplayName("응답 시간 초과로 UNKNOWN이 된 출금은 다음 실행에서 결과를 확인해 충당하고, 다시 출금하지 않는다")
    void recoverUnknownWithdrawal() {
        Fixtures.customer("C860000001", "시간초과", "800101-9600011");
        String account = Fixtures.account("C860000001", "DEMAND", 2_000_000);
        String loan = Fixtures.loan("C860000001", RepayMethod.EQUAL_PAYMENT, 12_000_000, 12, LocalDate.of(2027, 9, 1));
        Fixtures.registerRepayAccount(loan, account);
        LocalDate due = Fixtures.dueDate(loan, 1);

        // 수신 앱이 출금을 커밋한 뒤 3초 늦게 응답한다. 여신 앱의 읽기 시간 제한은 2초다.
        LoanSystems.post(DEPOSIT + "/test/delay?ms=3000", null);
        JsonNode first = Fixtures.autoTransfer(due, loan).body().get(0);
        assertThat(first.get("status").asString()).isEqualTo("UNKNOWN");

        LoanSystems.post(DEPOSIT + "/test/delay?ms=0", null);
        JsonNode second = Fixtures.autoTransfer(due, loan).body().get(0);

        assertThat(second.get("status").asString()).isEqualTo("PAID");
        assertThat(second.get("refNo").asString()).isEqualTo(first.get("refNo").asString());
        assertThat(second.get("message").asString()).startsWith("recovered");
        long withdrawals = LoanSystems.db("deposit", "deposit123")
                .sql("SELECT COUNT(*) FROM deposit_tx WHERE account_no = ? AND tx_type = 'WITHDRAW'")
                .param(account).query(Long.class).single();
        assertThat(withdrawals).isEqualTo(1);
        assertThat(Fixtures.balance(account)).isEqualTo(2_000_000 - Fixtures.payment(loan, 1));
    }
}
