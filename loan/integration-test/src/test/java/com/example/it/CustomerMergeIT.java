package com.example.it;

import static com.example.it.LoanSystems.CUSTOMER;
import static com.example.it.LoanSystems.DEPOSIT;
import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.example.loan.RepayMethod;

import tools.jackson.databind.JsonNode;

/** 5편 고객 정보 통합. 고객 원장 앱이 병합하면 수신과 여신 원장의 고객 번호가 함께 바뀐다. */
class CustomerMergeIT {

    @Test
    @DisplayName("같은 사람의 두 고객 번호를 병합하면 계좌와 대출이 남는 번호로 옮겨지고, 병합된 번호로는 계좌를 개설하지 못한다")
    void mergeMovesAccountsAndLoans() {
        Fixtures.customer("C850000001", "병합대상", "800101-9500011");
        Fixtures.customer("C850000002", "병합대상", "800101-9500011");
        String account = Fixtures.account("C850000002", "DEMAND", 500_000);
        String loan = Fixtures.loan("C850000002", RepayMethod.EQUAL_PAYMENT, 6_000_000, 12, LocalDate.of(2027, 8, 1));

        JsonNode merged = LoanSystems.post(CUSTOMER + "/customer-merges",
                Map.of("fromNo", "C850000002", "toNo", "C850000001", "reason", "통합 테스트")).body();

        assertThat(merged.get("status").asString()).isEqualTo("DONE");
        assertThat(merged.get("depositCount").asInt()).isEqualTo(1);
        assertThat(merged.get("loanCount").asInt()).isEqualTo(1);
        assertThat(LoanSystems.get(DEPOSIT + "/accounts/" + account).body().get("customerNo").asString())
                .isEqualTo("C850000001");
        // 병합 뒤에도 같은 고객의 계좌로 확인되어 상환 계좌로 등록된다.
        assertThat(Fixtures.registerRepayAccount(loan, account).status()).isEqualTo(200);

        LoanSystems.Response open = LoanSystems.post(DEPOSIT + "/accounts",
                Map.of("customerNo", "C850000002", "productType", "DEMAND", "amount", 0));
        assertThat(open.status()).isEqualTo(409);
        assertThat(open.body().get("code").asString()).isEqualTo("CUSTOMER_MERGED");
    }
}
