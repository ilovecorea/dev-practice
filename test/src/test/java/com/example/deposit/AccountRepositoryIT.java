package com.example.deposit;

import static org.assertj.core.api.Assertions.assertThat;

import java.sql.Connection;
import java.sql.Statement;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("integration")
class AccountRepositoryIT extends OracleTestSupport {

    @Test
    void 계좌를_만들고_잔액을_읽는다() throws Exception {
        try (Connection conn = connect()) {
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
