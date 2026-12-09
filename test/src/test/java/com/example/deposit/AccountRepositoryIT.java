package com.example.deposit;

import static org.assertj.core.api.Assertions.assertThat;

import java.sql.Connection;
import java.sql.Statement;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** Oracle 컨테이너에 테이블을 만들고, 저장한 잔액을 그대로 읽는지 확인하는 첫 통합 테스트. */
@Tag("integration")
class AccountRepositoryIT extends OracleTestSupport {

    @Test
    void 계좌를_만들고_잔액을_읽는다() throws Exception {
        try (Connection conn = connect()) {
            // 다른 테스트 클래스가 같은 컨테이너에 만든 테이블을 지우고 시작한다.
            dropTables(conn, "tx_history", "account_map", "account", "customer");
            try (Statement st = conn.createStatement()) {
                st.execute("CREATE TABLE account (account_no VARCHAR2(20) PRIMARY KEY, balance NUMBER(15) NOT NULL)");
            }
            AccountRepository repo = new AccountRepository(conn);
            repo.open("100-01-000001", 50_000);
            assertThat(repo.balance("100-01-000001")).isEqualTo(50_000);
        }
    }
}
