package com.example.loanapp;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/** 담보 예금의 질권 해제와, 담보 예금 해지 금액으로 하는 대출 상환. */
@Service
public class CollateralService {

    record Collateral(String loanNo, String accountNo, long pledgeId, String loanStatus, LocalDate maturityDate,
                      String repayAccountNo) {
    }

    public record Applied(int seq, long interest, long principal, String status) {
    }

    public record CollateralRepayment(String loanNo, long proceeds, Long depositTxId, boolean closeReplayed,
                                      List<Applied> applied,
                                      long surplus, Long surplusEventId, String loanStatus) {
    }

    private static final String FIND_COLLATERAL = """
            SELECT c.loan_no, c.account_no, c.pledge_id, a.status AS loan_status, a.maturity_date, a.repay_account_no
              FROM loan_collateral c
              JOIN loan_account a ON a.loan_no = c.loan_no
             WHERE c.loan_no = ? AND c.status = 'ACTIVE'""";

    private static final String FIND_UNPAID = """
            SELECT s.loan_no, s.seq, s.due_date, ? AS account_no,
                   s.interest - s.paid_interest AS interest_due, s.principal - s.paid_principal AS principal_due
              FROM loan_schedule s
             WHERE s.loan_no = ? AND s.status IN ('DUE', 'PARTIAL')
             ORDER BY s.seq""";

    private final JdbcClient jdbc;
    private final DepositClient deposit;
    private final RepaymentService repayment;
    private final OutboxService outbox;
    private final TransactionTemplate tx;

    public CollateralService(JdbcClient jdbc, DepositClient deposit, RepaymentService repayment, OutboxService outbox,
                             PlatformTransactionManager txManager) {
        this.jdbc = jdbc;
        this.deposit = deposit;
        this.repayment = repayment;
        this.outbox = outbox;
        this.tx = new TransactionTemplate(txManager);
    }

    private Optional<Collateral> find(String loanNo) {
        return jdbc.sql(FIND_COLLATERAL).param(loanNo).query(Collateral.class).optional();
    }

    /**
     * 대출이 완제(CLOSED)되었으면 질권 해제 이벤트를 아웃박스에 기록하고 담보를 RELEASING으로 바꾼다.
     * 호출한 쪽의 트랜잭션 안에서 실행된다. 실제 해제 요청은 OutboxService.relay 가 보낸다.
     */
    public Optional<Long> requestReleaseIfPaidOff(String loanNo) {
        Optional<Collateral> found = find(loanNo).filter(c -> c.loanStatus().equals("CLOSED"));
        return found.map(c -> {
            jdbc.sql("UPDATE loan_collateral SET status = 'RELEASING' WHERE loan_no = ?").param(loanNo).update();
            return outbox.add("PLEDGE_RELEASE", loanNo, Map.of("pledgeId", String.valueOf(c.pledgeId())));
        });
    }

    /**
     * 대출 만기일 이후에 담보 예금을 해지하고, 해지 금액으로 남은 회차를 갚는다. 남는 돈은 아웃박스로 고객 계좌에 입금한다.
     * 해지 응답을 받지 못했으면 같은 요청을 다시 보내면 된다. 참조 번호가 같으므로 수신 시스템은 해지를 다시 하지 않고
     * 처음 해지한 결과를 돌려준다.
     */
    public CollateralRepayment repayWithCollateral(String loanNo, LocalDate baseDate) {
        Collateral c = find(loanNo)
                .orElseThrow(() -> new IllegalArgumentException("효력이 있는 담보 없음: " + loanNo));
        if (baseDate.isBefore(c.maturityDate())) {
            throw new IllegalArgumentException("대출 만기 전: 만기일 " + c.maturityDate());
        }
        String refNo = loanNo + "-COLLATERAL-" + baseDate;
        DepositClient.CloseResult closed = deposit.closeAsPledgee(c.accountNo(), c.pledgeId(), refNo);

        // 담보 실행 표시, 회차 충당, 남는 돈의 입금 이벤트 기록을 한 트랜잭션으로 처리한다.
        return tx.execute(status -> {
            jdbc.sql("UPDATE loan_collateral SET status = 'EXECUTED', closed_at = SYSTIMESTAMP WHERE loan_no = ?")
                    .param(loanNo).update();
            List<DueInstallment> dues = jdbc.sql(FIND_UNPAID).params(c.accountNo(), loanNo)
                    .query(DueInstallment.class).list();
            long remaining = closed.amount();
            List<Applied> applied = new ArrayList<>();
            for (DueInstallment due : dues) {
                long amount = Math.min(remaining, due.totalDue());
                if (amount == 0) {
                    break;
                }
                RepaymentService.Applied a = repayment.apply(due, amount, baseDate, closed.txId());
                applied.add(new Applied(due.seq(), a.interest(), a.principal(), a.status()));
                remaining -= amount;
            }
            Long surplusEventId = null;
            if (remaining > 0) {
                surplusEventId = outbox.add("SURPLUS_DEPOSIT", loanNo, Map.of(
                        "accountNo", c.repayAccountNo(), "amount", String.valueOf(remaining), "refNo", refNo + "-SURPLUS"));
            }
            String loanStatus = jdbc.sql("SELECT status FROM loan_account WHERE loan_no = ?").param(loanNo)
                    .query(String.class).single();
            return new CollateralRepayment(loanNo, closed.amount(), closed.txId(), closed.replayed(), applied,
                    remaining, surplusEventId, loanStatus);
        });
    }
}
