package com.example.rule;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 실명확인 기록과 함께 계좌를 개설하고, 거래마다 실명확인이 필요한지 판정한다.
 *
 * <p>금융 업무 규정 실습 2편 "Java로 실명확인 기록과 함께 계좌 개설하기" 절에서 쓴다.
 *
 * <p>실행: {@code ./gradlew -q realName}. 먼저 {@code db/04_realname.sql}, {@code db/05_realname_data.sql} 을 실행해 둔다. 다시 실행하려면 {@code db/06_reset_realname.sql} 로 실습 데이터를 지운다.
 *
 * <p>환경 변수: {@code RN_ENC_KEY}, {@code RN_HASH_KEY}(둘 다 필수. 실습에서는 {@code openssl rand -base64 32} 로 만든다), {@code DB_URL}(기본값 {@code jdbc:oracle:thin:@//localhost:1521/FREEPDB1}). DB 계정은 rulebook으로 고정한다.
 */
public class RealNameDemo {

    public static void main(String[] args) throws Exception {
        String url = System.getenv().getOrDefault("DB_URL", "jdbc:oracle:thin:@//localhost:1521/FREEPDB1");
        String encKey = System.getenv("RN_ENC_KEY");
        String hashKey = System.getenv("RN_HASH_KEY");
        if (encKey == null || hashKey == null) {
            System.err.println("RN_ENC_KEY, RN_HASH_KEY 환경 변수를 설정하세요");
            System.exit(1);
        }
        RealNameNo rn = new RealNameNo(encKey, hashKey);

        try (Connection conn = DriverManager.getConnection(url, "rulebook", "rulebook123")) {
            conn.setAutoCommit(false);

            // 1. 고객 등록, 실명확인 기록, 계좌 개설을 한 트랜잭션으로 처리한다
            openAccount(conn, rn, "C0001", "개인", "홍길동", "주민등록번호", "001301-3000000",
                    "주민등록증", "110-001-000001");
            conn.commit();
            printCustomer(conn, rn, "C0001");

            // 2. 같은 실명번호로 다른 고객번호를 만들면 rn_hash의 UNIQUE 제약에 걸린다
            tryOpen(conn, rn, "C0002", "개인", "홍길동", "주민등록번호", "001301-3000000",
                    "주민등록증", "110-001-000002");

            // 3. 법인 고객을 주민등록증으로 확인하면 rn_doc_rule 외래 키에 걸린다
            tryOpen(conn, rn, "C0003", "법인", "가나상사", "사업자등록번호", "000-00-00000",
                    "주민등록증", "110-001-000003");

            // 4. 거래마다 실명확인이 필요한지 판정한다
            RealNameCheckPolicy policy = new RealNameCheckPolicy(new RegParam(conn));
            LocalDate today = LocalDate.of(2026, 12, 9);
            print(policy, RealNameCheckPolicy.TxType.OPEN_ACCOUNT, 0, false, today);
            print(policy, RealNameCheckPolicy.TxType.CONTINUING, 5_000_000, true, today);
            // 생략 한도와 같은 금액, 한도를 1원 넘는 금액을 차례로 판정한다
            print(policy, RealNameCheckPolicy.TxType.CASH_REMIT, 1_000_000, false, today);
            print(policy, RealNameCheckPolicy.TxType.CASH_REMIT, 1_000_001, false, today);
        }
    }

    /** 고객, 실명확인 기록, 계좌를 차례로 넣는다. 커밋은 호출한 쪽에서 한다. */
    static void openAccount(Connection conn, RealNameNo rn, String custNo, String custType, String name,
                            String rnType, String rnValue, String idDoc, String acctNo) throws Exception {
        // 실명번호는 암호문, 중복 확인용 해시, 화면 표시용 마스킹 값으로 나눠 저장한다
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO customer (cust_no, cust_type, cust_name, rn_type, rn_enc, rn_hash, rn_masked) VALUES (?, ?, ?, ?, ?, ?, ?)")) {
            ps.setString(1, custNo);
            ps.setString(2, custType);
            ps.setString(3, name);
            ps.setString(4, rnType);
            ps.setBytes(5, rn.encrypt(rnValue));
            ps.setBytes(6, rn.hash(rnValue));
            ps.setString(7, RealNameNo.mask(rnValue));
            ps.executeUpdate();
        }
        // 누가 언제 어떤 증표로 확인했는지와 차명거래 금지를 설명했는지(explained)를 남긴다
        long checkId;
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO rn_check (cust_no, cust_type, rn_type, id_doc, checked_at, checker_id, explained) VALUES (?, ?, ?, ?, ?, ?, 'Y')",
                new String[] {"check_id"})) {
            ps.setString(1, custNo);
            ps.setString(2, custType);
            ps.setString(3, rnType);
            ps.setString(4, idDoc);
            ps.setTimestamp(5, Timestamp.valueOf(LocalDateTime.now()));
            ps.setString(6, "T0101");
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                checkId = keys.getLong(1);
            }
        }
        // 계좌에는 개설 근거가 된 실명확인 기록의 번호를 함께 넣는다
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO account (acct_no, cust_no, opened_at, rn_check_id) VALUES (?, ?, SYSTIMESTAMP, ?)")) {
            ps.setString(1, acctNo);
            ps.setString(2, custNo);
            ps.setLong(3, checkId);
            ps.executeUpdate();
        }
    }

    /** 개설을 시도하고, 제약 조건에 걸리면 되돌린 뒤 오류의 첫 줄만 출력한다. */
    static void tryOpen(Connection conn, RealNameNo rn, String custNo, String custType, String name,
                        String rnType, String rnValue, String idDoc, String acctNo) throws Exception {
        try {
            openAccount(conn, rn, custNo, custType, name, rnType, rnValue, idDoc, acctNo);
            conn.commit();
            System.out.println(custNo + " 개설 완료");
        } catch (SQLException e) {
            conn.rollback();
            System.out.println(custNo + " 개설 실패: " + e.getMessage().lines().findFirst().orElse(""));
        }
    }

    /** 저장된 마스킹 값과 암호문 길이를 출력한다. 복호화한 값도 마스킹해서 출력한다. */
    static void printCustomer(Connection conn, RealNameNo rn, String custNo) throws Exception {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT rn_masked, rn_enc FROM customer WHERE cust_no = ?")) {
            ps.setString(1, custNo);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                byte[] enc = rs.getBytes(2);
                System.out.printf("%s 개설 완료  표시 %s  저장 %d바이트  복호화 %s%n",
                        custNo, rs.getString(1), enc.length, RealNameNo.mask(rn.decrypt(enc)));
            }
        }
    }

    static void print(RealNameCheckPolicy policy, RealNameCheckPolicy.TxType type, long amount,
                      boolean verified, LocalDate date) throws SQLException {
        RealNameCheckPolicy.Decision d = policy.decide(type, amount, verified, date);
        System.out.printf("%-15s %,12d원  실명확인 %s  %s%n", type, amount, d.required() ? "필요" : "생략", d.reason());
    }
}
