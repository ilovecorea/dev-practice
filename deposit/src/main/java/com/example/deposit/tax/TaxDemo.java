package com.example.deposit.tax;

import com.example.deposit.account.AccountOpenService;
import com.example.deposit.account.OpenAccountRequest;
import com.example.deposit.account.RealNameCrypto;
import com.example.deposit.installment.InstallmentCloseResult;
import com.example.deposit.installment.InstallmentService;
import com.example.deposit.settle.SettleResult;
import com.example.deposit.settle.SettlementService;
import com.example.deposit.time.CloseResult;
import com.example.deposit.time.TimeDepositService;
import com.example.deposit.txn.TransactionService;
import com.example.deposit.txn.TxnRequest;
import com.example.deposit.txn.TxnType;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import javax.sql.DataSource;
import oracle.ucp.jdbc.PoolDataSource;
import oracle.ucp.jdbc.PoolDataSourceFactory;

public class TaxDemo {

    public static void main(String[] args) throws Exception {
        DataSource ds = pooledDataSource();
        AccountOpenService open = new AccountOpenService(ds, RealNameCrypto.fromEnv());
        WithholdingService withholding = new WithholdingService();

        System.out.println("[1] 이자별 원천징수 세금");
        System.out.println("        이자    이자소득세  지방소득세   세금 합계   세후 이자");
        for (long interest : new long[] {300_000, 25_205, 22_841, 2_609, 298, 50}) {
            WithholdingTax.Result r = WithholdingTax.compute(interest);
            System.out.printf("%,12d %,12d %,10d %,11d %,11d%n", r.interest(), r.incomeTax(), r.localTax(),
                    r.total(), r.netInterest());
        }

        System.out.println();
        System.out.println("[2] 정기예금 10,000,000원 12개월 만기해지");
        TimeDepositService time = new TimeDepositService(ds, withholding);
        String t = open.open(new OpenAccountRequest("김수신", "01", "9001011000001", null, null, null, "201", 12),
                LocalDate.parse("2026-03-15")).accountNo();
        time.deposit(t, 10_000_000, "01", LocalDate.parse("2026-03-15"));
        CloseResult c = time.close(t, "01", LocalDate.parse("2027-03-15"));
        System.out.printf("  이자 %,d원, 지급액 %,d원%n", c.interest(), c.payAmount());
        printHistory(ds, t);

        System.out.println();
        System.out.println("[3] 정기적금 월 100,000원 12회 만기해지");
        InstallmentService inst = new InstallmentService(ds, withholding);
        LocalDate o = LocalDate.parse("2026-01-10");
        String s = open.open(new OpenAccountRequest("김수신", "01", "9001011000001", null, null, null, "301", 12), o)
                .accountNo();
        inst.start(s, 100_000, "01", o);
        for (int round = 2; round <= 12; round++) {
            inst.pay(s, "01", o.plusMonths(round - 1));
        }
        InstallmentCloseResult ic = inst.close(s, "01", LocalDate.parse("2027-01-10"));
        System.out.printf("  원금 %,d원, 이자 %,d원, 지급액 %,d원%n", ic.principal(), ic.interest(), ic.payAmount());
        printHistory(ds, s, 12);

        System.out.println();
        System.out.println("[4] 보통예금 10,000,000원 2026년 6월 결산");
        SettlementService settle = new SettlementService(ds, withholding);
        LocalDate d = LocalDate.parse("2026-01-05");
        String a = open.open(new OpenAccountRequest("김수신", "01", "9001011000001", null, null, null, "101", null), d)
                .accountNo();
        new TransactionService(ds).deposit(new TxnRequest(a, 10_000_000, "01", "현금입금", d));
        SettleResult r = settle.settle(a, LocalDate.parse("2026-06-21"));
        System.out.printf("  이자 계산 기간 %s ~ %s(%d일), 결산이자 %,d원%n", r.from(), r.to().minusDays(1), r.days(),
                r.interest());
        printHistory(ds, a);
    }

    private static void printHistory(DataSource ds, String accountNo) throws Exception {
        printHistory(ds, accountNo, 0);
    }

    /** 거래 내역을 출력한다. skipUntil 이 0보다 크면 2번부터 그 순번까지의 거래는 줄여서 보여 준다. */
    private static void printHistory(DataSource ds, String accountNo, int skipUntil) throws Exception {
        String sql = """
                SELECT txn_seq, TO_CHAR(biz_date, 'YYYY-MM-DD'), txn_type, amount, balance_after, memo
                  FROM txn_history
                 WHERE account_no = ?
                 ORDER BY txn_seq""";
        try (Connection conn = ds.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, accountNo);
            try (ResultSet rs = ps.executeQuery()) {
                System.out.println("  " + accountNo + " 거래 내역");
                while (rs.next()) {
                    int seq = rs.getInt(1);
                    if (seq > 1 && seq <= skipUntil) {
                        if (seq == skipUntil) {
                            System.out.println("    ... 2~" + skipUntil + "회차 입금 생략");
                        }
                        continue;
                    }
                    System.out.printf("    %2d %s %-4s %,12d %,12d %s%n", seq, rs.getString(2),
                            TxnType.of(rs.getString(3)).label(), rs.getLong(4), rs.getLong(5), rs.getString(6));
                }
            }
        }
    }

    /** 연결을 재사용하는 커넥션 풀. 8편의 InstallmentDemo 와 같다. */
    private static DataSource pooledDataSource() throws Exception {
        PoolDataSource pool = PoolDataSourceFactory.getPoolDataSource();
        pool.setConnectionFactoryClassName("oracle.jdbc.pool.OracleDataSource");
        pool.setURL(System.getenv().getOrDefault("DB_URL", "jdbc:oracle:thin:@//localhost:1521/ORCLPDB1"));
        pool.setUser(System.getenv().getOrDefault("DB_USER", "deposit"));
        pool.setPassword(System.getenv().getOrDefault("DB_PASSWORD", "deposit123"));
        pool.setInitialPoolSize(2);
        pool.setMaxPoolSize(5);
        return pool;
    }
}
