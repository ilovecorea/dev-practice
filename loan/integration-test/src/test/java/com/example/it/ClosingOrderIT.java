package com.example.it;

import static com.example.it.LoanSystems.DEPOSIT;
import static com.example.it.LoanSystems.LOAN;
import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.example.loan.RepayMethod;

/**
 * 7편 마감 순서. 영업일은 다른 테스트의 상환일보다 앞선 2026-02-25로 잡는다.
 * 여신 자동이체 작업은 대출 번호를 가리지 않고 그날까지 갚을 회차를 모두 처리하기 때문이다.
 */
class ClosingOrderIT {

    private static final LocalDate BIZ_DATE = LocalDate.of(2026, 2, 25);

    private static LoanSystems.Response run(String app, String job) {
        return LoanSystems.post(app + "/closing/jobs/" + job + "?date=" + BIZ_DATE, null);
    }

    @Test
    @DisplayName("일괄 입금 전에는 자동이체를 시작하지 않고, 의존 관계 순서대로 실행하면 대사가 모두 일치한다")
    void closingOrder() {
        Fixtures.customer("C870000001", "마감순서", "800101-9700011");
        String account = Fixtures.account("C870000001", "DEMAND", 0);
        String loan = Fixtures.loan("C870000001", RepayMethod.EQUAL_PAYMENT, 2_400_000, 12, LocalDate.of(2026, 1, 25));
        Fixtures.registerRepayAccount(loan, account);
        var deposit = LoanSystems.db("deposit", "deposit123");
        // 급여 입금 파일 한 줄과, 앞 영업일의 마지막 거래 번호(이 번호 뒤의 거래가 이 영업일의 거래다).
        deposit.sql("INSERT INTO deposit_bulk_credit (biz_date, line_no, account_no, amount, ref_no) VALUES (?, 1, ?, 2000000, 'SAL-IT-0001')")
                .params(BIZ_DATE, account).update();
        deposit.sql("INSERT INTO deposit_close (biz_date, last_tx_id) SELECT ?, NVL(MAX(tx_id), 0) FROM deposit_tx")
                .param(BIZ_DATE.minusDays(1)).update();

        LoanSystems.Response early = run(LOAN, "AUTO_TRANSFER");
        assertThat(early.status()).isEqualTo(409);
        assertThat(early.body().get("code").asString()).isEqualTo("PRECEDING_JOB_NOT_DONE");

        assertThat(run(DEPOSIT, "BULK_CREDIT").body().get("status").asString()).isEqualTo("DONE");
        assertThat(run(LOAN, "AUTO_TRANSFER").body().get("status").asString()).isEqualTo("DONE");
        assertThat(run(LOAN, "OUTBOX_RELAY").body().get("status").asString()).isEqualTo("DONE");
        assertThat(run(LOAN, "DELINQUENCY").body().get("message").asString()).startsWith("연체 회차 0건");
        assertThat(run(DEPOSIT, "BALANCE_CLOSE").body().get("status").asString()).isEqualTo("DONE");
        assertThat(run(LOAN, "RECON").body().get("message").asString()).isEqualTo("대사 1건, 일치 1건, 불일치 0건");
        assertThat(Fixtures.balance(account)).isEqualTo(2_000_000 - Fixtures.payment(loan, 1));
    }
}
