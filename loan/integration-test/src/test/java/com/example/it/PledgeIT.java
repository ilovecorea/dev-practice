package com.example.it;

import static com.example.it.LoanSystems.DEPOSIT;
import static com.example.it.LoanSystems.LOAN;
import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** 3편 예금담보대출과 질권. 여신 앱이 대출 실행 전에 수신 앱에 질권을 설정한다. */
class PledgeIT {

    private static Map<String, Object> securedLoan(String customerNo, String collateral, long amount) {
        Map<String, Object> req = new HashMap<>();
        req.put("customerNo", customerNo);
        req.put("collateralAccountNo", collateral);
        req.put("amount", amount);
        req.put("annualRate", new BigDecimal("0.05"));
        req.put("months", 12);
        req.put("loanDate", "2027-06-15");
        req.put("repayAccountNo", null);
        return req;
    }

    @Test
    @DisplayName("질권이 설정된 정기예금은 고객이 출금하거나 해지할 수 없다(409, PLEDGED)")
    void pledgedDepositIsRestricted() {
        Fixtures.customer("C820000001", "질권설정", "800101-9200011");
        String time = Fixtures.account("C820000001", "TIME", 10_000_000);

        LoanSystems.Response opened = LoanSystems.post(LOAN + "/secured-loans", securedLoan("C820000001", time, 5_000_000));
        assertThat(opened.status()).isEqualTo(200);
        assertThat(opened.body().get("pledgeId").asLong()).isPositive();

        LoanSystems.Response withdraw = LoanSystems.post(DEPOSIT + "/accounts/" + time + "/withdrawals",
                Map.of("amount", 1_000, "partialAllowed", false, "refNo", "IT-PLEDGE-W1"));
        Map<String, Object> close = new HashMap<>();
        close.put("pledgeId", null);
        close.put("holdId", null);
        close.put("refNo", "IT-PLEDGE-C1");
        LoanSystems.Response closed = LoanSystems.post(DEPOSIT + "/accounts/" + time + "/close", close);

        assertThat(withdraw.status()).isEqualTo(409);
        assertThat(withdraw.body().get("code").asString()).isEqualTo("PLEDGED");
        assertThat(closed.status()).isEqualTo(409);
        assertThat(closed.body().get("code").asString()).isEqualTo("PLEDGED");
        assertThat(Fixtures.balance(time)).isEqualTo(10_000_000);
    }

    @Test
    @DisplayName("입출금이 자유로운 예금은 담보로 잡지 않아 대출을 실행하지 않는다(409, NOT_PLEDGEABLE)")
    void demandDepositIsNotPledgeable() {
        Fixtures.customer("C820000002", "입출금예금", "800101-9200022");
        String demand = Fixtures.account("C820000002", "DEMAND", 10_000_000);

        LoanSystems.Response res = LoanSystems.post(LOAN + "/secured-loans", securedLoan("C820000002", demand, 5_000_000));

        assertThat(res.status()).isEqualTo(409);
        assertThat(res.body().get("message").asString()).contains("NOT_PLEDGEABLE");
        long loans = LoanSystems.db("loan", "loan123")
                .sql("SELECT COUNT(*) FROM loan_account WHERE customer_no = 'C820000002'").query(Long.class).single();
        assertThat(loans).isZero();
    }
}
