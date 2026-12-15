package com.example.loanapp;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;

/** 자동이체 출금 계좌를 등록한다. 계좌가 채무자 본인의 정상 계좌인지 수신 시스템에 조회해 확인한다. */
@Service
public class RepayAccountService {

    private final JdbcClient jdbc;
    private final DepositClient deposit;

    public RepayAccountService(JdbcClient jdbc, DepositClient deposit) {
        this.jdbc = jdbc;
        this.deposit = deposit;
    }

    public void register(String loanNo, String accountNo) {
        String customerNo = jdbc.sql("SELECT customer_no FROM loan_account WHERE loan_no = ? AND status = 'ACTIVE'")
                .param(loanNo).query(String.class).optional()
                .orElseThrow(() -> new IllegalArgumentException("대출 없음: " + loanNo));
        DepositClient.Account account = deposit.findAccount(accountNo);
        if (account == null) {
            throw new IllegalArgumentException("계좌 없음: " + accountNo);
        }
        if (!account.status().equals("ACTIVE")) {
            throw new IllegalArgumentException("거래할 수 없는 계좌: " + accountNo);
        }
        if (!account.customerNo().equals(customerNo)) {
            throw new IllegalArgumentException("채무자 본인 계좌가 아님: 대출 " + customerNo + ", 계좌 " + account.customerNo());
        }
        jdbc.sql("UPDATE loan_account SET repay_account_no = ? WHERE loan_no = ?").params(accountNo, loanNo).update();
    }
}
