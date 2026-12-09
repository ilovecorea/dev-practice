package com.example.deposit;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * 계좌번호를 가명 처리하는 두 방법을 1만 명 데이터로 비교한다.
 * 결과를 출력해 확인하는 테스트라서 단정문이 없다.
 */
@Tag("integration")
class MaskCollisionIT extends OracleTestSupport {

    @Test
    void 해시_6자리로_바꾸면_번호가_겹친다() throws Exception {
        try (Connection conn = connect();
             Statement drop = conn.createStatement()) {
            dropTables(conn, "tx_history", "account_map", "account", "customer");
            SqlScript.run(conn, "/db/schema.sql", null);
            new TestDataGenerator(20261209L).generate(conn, 10_000);
            conn.setAutoCommit(true);
            // 바꾼 뒤의 번호를 미리 계산해, 전체 건수에서 서로 다른 번호 수를 빼 겹치는 수를 구한다.
            try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(
                    "SELECT COUNT(*) - COUNT(DISTINCT SUBSTR(account_no, 1, 7) || LPAD(MOD(TO_NUMBER(SUBSTR("
                            + "STANDARD_HASH('practice-only-key' || account_no, 'SHA256'), 1, 12), 'XXXXXXXXXXXX'), 1000000), 6, '0')) "
                            + "FROM account")) {
                rs.next();
                System.out.println("겹치는 번호 수: " + rs.getLong(1));
            }
            // 실제로 바꾸면 기본 키가 겹쳐 UPDATE 가 실패한다. 그 오류 메시지를 출력한다.
            try {
                SqlScript.run(conn, "/db/mask-hash.sql", "practice-only-key");
            } catch (SQLException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    @Test
    void 대응표로_바꾸면_번호가_겹치지_않는다() throws Exception {
        try (Connection conn = connect();
             Statement st = conn.createStatement()) {
            dropTables(conn, "tx_history", "account_map", "account", "customer");
            SqlScript.run(conn, "/db/schema.sql", null);
            new TestDataGenerator(20261209L).generate(conn, 10_000);
            conn.setAutoCommit(true);
            SqlScript.run(conn, "/db/mask.sql", "practice-only-key");
            // 계좌 수와 서로 다른 번호 수가 같으면 겹친 번호가 없다.
            try (ResultSet rs = st.executeQuery("SELECT COUNT(*), COUNT(DISTINCT account_no) FROM account")) {
                rs.next();
                System.out.println("계좌 수: " + rs.getLong(1) + ", 서로 다른 번호 수: " + rs.getLong(2));
            }
            // 새 번호가 다른 계좌의 원래 번호와 같으면 원래 계좌를 짐작할 수 있으므로 0건이어야 한다.
            try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM account a JOIN account_map m ON a.account_no = m.old_no")) {
                rs.next();
                System.out.println("다른 계좌의 원래 번호와 같은 번호: " + rs.getLong(1));
            }
        }
    }
}
