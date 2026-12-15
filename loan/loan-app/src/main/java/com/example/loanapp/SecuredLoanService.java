package com.example.loanapp;

import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

/** 예금담보대출 실행. 수신 시스템에 질권을 먼저 설정하고, 그다음 대출 원장을 저장한다. */
@Service
public class SecuredLoanService {

    private static final Logger log = LoggerFactory.getLogger(SecuredLoanService.class);

    /** 담보 인정 비율. 예금 잔액의 90%까지만 빌려준다(실습에서 정한 값). */
    static final int LTV_PERCENT = 90;

    public record OpenRequest(String customerNo, String collateralAccountNo, long amount, BigDecimal annualRate,
                              int months, LocalDate loanDate, String repayAccountNo) {
    }

    public record Opened(String loanNo, long amount, String collateralAccountNo, long pledgeId) {
    }

    private final JdbcClient jdbc;
    private final DepositClient deposit;
    private final TransactionTemplate tx;
    private final CustomerClient customers;

    public SecuredLoanService(JdbcClient jdbc, DepositClient deposit, TransactionTemplate tx, CustomerClient customers) {
        this.jdbc = jdbc;
        this.deposit = deposit;
        this.tx = tx;
        this.customers = customers;
    }

    public Opened open(OpenRequest req) {
        customers.requireActive(req.customerNo());
        DepositClient.Account account = deposit.findAccount(req.collateralAccountNo());
        if (account == null) {
            throw new IllegalArgumentException("계좌 없음: " + req.collateralAccountNo());
        }
        if (!account.customerNo().equals(req.customerNo())) {
            throw new IllegalArgumentException("채무자 본인 예금이 아님: 대출 " + req.customerNo() + ", 계좌 " + account.customerNo());
        }
        long limit = account.balance() * LTV_PERCENT / 100;
        if (req.amount() > limit) {
            throw new IllegalArgumentException("담보 한도 초과: 신청 " + req.amount() + "원, 한도 " + limit + "원");
        }
        List<Installment> schedule = ScheduleCalculator.calculate(RepayMethod.BULLET, req.amount(),
                req.annualRate(), req.months(), req.loanDate());
        String loanNo = jdbc.sql("SELECT 'L' || TO_CHAR(SYSDATE, 'YYYYMMDD') || LPAD(loan_no_seq.NEXTVAL, 5, '0') FROM DUAL")
                .query(String.class).single();

        // 1. 수신 시스템에 질권을 설정한다. 여기서 거절되면 대출 원장은 만들지 않는다.
        DepositClient.Pledge pledge = deposit.createPledge(req.collateralAccountNo(), loanNo, req.amount());
        try {
            // 2. 대출 원장, 상환 스케줄, 담보 내역을 한 트랜잭션으로 저장한다.
            tx.executeWithoutResult(status -> save(req, loanNo, schedule, pledge));
        } catch (RuntimeException e) {
            // 3. 저장에 실패하면 1에서 설정한 질권을 해제한다(보상 거래).
            log.warn("대출 {} 저장 실패, 질권 {} 해제: {}", loanNo, pledge.pledgeId(), e.getMessage());
            deposit.releasePledge(pledge.pledgeId(), loanNo);
            throw e;
        }
        return new Opened(loanNo, req.amount(), req.collateralAccountNo(), pledge.pledgeId());
    }

    private void save(OpenRequest req, String loanNo, List<Installment> schedule, DepositClient.Pledge pledge) {
        jdbc.sql("""
                        INSERT INTO loan_account (loan_no, customer_no, repay_method, loan_amount, balance,
                                                  annual_rate, term_months, loan_date, maturity_date, repay_account_no)
                        VALUES (?, ?, 'BULLET', ?, ?, ?, ?, ?, ?, ?)""")
                .params(loanNo, req.customerNo(), req.amount(), req.amount(), req.annualRate(), req.months(),
                        Date.valueOf(req.loanDate()), Date.valueOf(schedule.getLast().dueDate()), req.repayAccountNo())
                .update();
        for (Installment i : schedule) {
            jdbc.sql("""
                            INSERT INTO loan_schedule (loan_no, seq, due_date, principal, interest, payment, balance_after)
                            VALUES (?, ?, ?, ?, ?, ?, ?)""")
                    .params(loanNo, i.seq(), Date.valueOf(i.dueDate()), i.principal(), i.interest(), i.payment(),
                            i.balanceAfter())
                    .update();
        }
        jdbc.sql("INSERT INTO loan_collateral (loan_no, account_no, pledge_id, amount) VALUES (?, ?, ?, ?)")
                .params(loanNo, req.collateralAccountNo(), pledge.pledgeId(), req.amount()).update();
    }
}
