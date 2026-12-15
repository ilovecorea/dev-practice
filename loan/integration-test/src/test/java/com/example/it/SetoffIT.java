package com.example.it;

import static com.example.it.LoanSystems.LOAN;
import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.example.loan.RepayMethod;

import tools.jackson.databind.JsonNode;

/** 4편 상계. 여신 앱이 수신 앱에 고객 계좌 목록을 조회하고, 지급정지한 뒤 출금한다. */
class SetoffIT {

    @Test
    @DisplayName("만기가 된 대출을 입출금 예금과 상계해 완제하고, 질권이 설정된 예금은 상계 대상에서 뺀다")
    void setoffAtMaturity() {
        Fixtures.customer("C840000001", "상계대상", "800101-9400011");
        String demand = Fixtures.account("C840000001", "DEMAND", 3_000_000);
        String time = Fixtures.account("C840000001", "TIME", 2_000_000);
        // 정기예금에는 다른 대출(예금담보대출)의 질권을 설정해 둔다.
        Map<String, Object> secured = new HashMap<>();
        secured.put("customerNo", "C840000001");
        secured.put("collateralAccountNo", time);
        secured.put("amount", 1_000_000);
        secured.put("annualRate", new BigDecimal("0.05"));
        secured.put("months", 12);
        secured.put("loanDate", "2027-07-01");
        secured.put("repayAccountNo", null);
        assertThat(LoanSystems.post(LOAN + "/secured-loans", secured).status()).isEqualTo(200);

        String loan = Fixtures.loan("C840000001", RepayMethod.BULLET, 1_000_000, 1, LocalDate.of(2027, 7, 1));
        LocalDate maturity = Fixtures.dueDate(loan, 1);

        JsonNode notice = LoanSystems.post(LOAN + "/loans/" + loan + "/setoff-notice?date=" + maturity, null).body();
        assertThat(notice.get("holds")).hasSize(1);
        assertThat(notice.get("holds").get(0).get("accountNo").asString()).isEqualTo(demand);
        assertThat(notice.get("excluded").get(0).get("accountNo").asString()).isEqualTo(time);
        assertThat(notice.get("excluded").get(0).get("reason").asString()).isEqualTo("PLEDGED");

        JsonNode result = LoanSystems.post(LOAN + "/loans/" + loan + "/setoff?arrivalDate=" + maturity, null).body();
        long total = notice.get("payoffAtSentDate").asLong();

        assertThat(result.get("loanStatus").asString()).isEqualTo("CLOSED");
        assertThat(result.get("loanBalance").asLong()).isZero();
        assertThat(result.get("used").get(0).get("taken").asLong()).isEqualTo(total);
        assertThat(Fixtures.balance(demand)).isEqualTo(3_000_000 - total);
        assertThat(Fixtures.balance(time)).isEqualTo(2_000_000);
    }
}
