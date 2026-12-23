package com.example.deposit.account;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.time.ZoneId;
import oracle.jdbc.pool.OracleDataSource;

/** 계좌 개설 거래를 여러 경우로 실행해 본다. 실명번호는 실습용으로 지어낸 값이다. */
public class AccountOpenDemo {

    public static void main(String[] args) throws Exception {
        OracleDataSource ds = new OracleDataSource();
        ds.setURL(System.getenv().getOrDefault("DB_URL", "jdbc:oracle:thin:@//localhost:1521/ORCLPDB1"));
        ds.setUser(System.getenv().getOrDefault("DB_USER", "deposit"));
        ds.setPassword(System.getenv().getOrDefault("DB_PASSWORD", "deposit123"));

        RealNameCrypto crypto = RealNameCrypto.fromEnv();
        AccountOpenService service = new AccountOpenService(ds, crypto);
        LocalDate today = LocalDate.now(ZoneId.of("Asia/Seoul"));

        run("1. 신규 고객, 보통예금", service, today, new OpenAccountRequest(
                "김수신", "01", "9001011000001", "서울시 중구 세종대로 1", "010-0000-0001", null, "101", null));
        run("2. 같은 고객, 정기예금 12개월", service, today, new OpenAccountRequest(
                "김수신", "01", "9001011000001", null, null, null, "201", 12));
        run("3. 신규 고객, 주소와 전화번호 없음", service, today, new OpenAccountRequest(
                "이예금", "01", "9202022000002", null, null, null, "101", null));
        run("4. 정기적금 60개월", service, today, new OpenAccountRequest(
                "김수신", "01", "9001011000001", null, null, null, "301", 60));
        run("5. 실명번호 12자리", service, today, new OpenAccountRequest(
                "박적금", "01", "900101100000", "서울시 중구 세종대로 2", "010-0000-0003", null, "101", null));
        run("6. 3년 뒤, 주소와 전화번호 없이 개설", service, today.plusYears(3), new OpenAccountRequest(
                "김수신", "01", "9001011000001", null, null, null, "101", null));

        printAccounts(ds, crypto);
    }

    private static void run(String title, AccountOpenService service, LocalDate bizDate, OpenAccountRequest req) {
        try {
            OpenAccountResult r = service.open(req, bizDate);
            System.out.printf("%s -> 계좌 %s, 고객 %d, 신규고객 %s, 만기 %s%n",
                    title, r.accountNo(), r.customerNo(), r.newCustomer(), r.maturityDate());
        } catch (DepositException e) {
            System.out.printf("%s -> 거절 [%s] %s%n", title, e.code(), e.getMessage());
        }
    }

    private static void printAccounts(OracleDataSource ds, RealNameCrypto crypto) throws Exception {
        String sql = """
                SELECT a.account_no, c.customer_name, c.real_name_enc, p.product_name, a.open_date, a.maturity_date
                  FROM account a
                  JOIN customer c ON c.customer_no = a.customer_no
                  JOIN product p ON p.product_code = a.product_code
                 ORDER BY a.account_no
                """;
        System.out.println();
        System.out.println("계좌번호     고객    실명번호         상품      개설일      만기일      검증");
        try (Connection conn = ds.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String accountNo = rs.getString(1);
                String rn = crypto.decrypt(rs.getBytes(3));
                System.out.printf("%s  %s  %s  %s  %s  %s  %s%n",
                        accountNo, rs.getString(2), mask(rn), rs.getString(4),
                        rs.getDate(5), rs.getDate(6), AccountNumber.isValid(accountNo) ? "OK" : "NG");
            }
        }
    }

    /** 화면과 로그에는 주민등록번호 뒤 6자리를 가린다. */
    static String mask(String rn) {
        return rn.substring(0, 6) + "-" + rn.charAt(6) + "******";
    }
}
