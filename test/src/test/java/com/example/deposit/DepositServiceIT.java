package com.example.deposit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;

import java.sql.Connection;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** 커버리지 보고서에서 한 번도 실행되지 않은 오류 처리(계좌 없음)를 시험한다. */
@Tag("integration")
class DepositServiceIT extends OracleTestSupport {

    private static Connection conn;

    @BeforeAll
    static void createSchema() throws Exception {
        conn = connect();
        dropTables(conn, "tx_history", "account_map", "account", "customer");
        try (var st = conn.createStatement()) {
            st.execute("BEGIN EXECUTE IMMEDIATE 'DROP SEQUENCE acct_seq'; EXCEPTION WHEN OTHERS THEN NULL; END;");
        }
        SqlScript.run(conn, "/db/scenario-schema.sql", null);
    }

    @Test
    void 없는_계좌에_입금하면_E100() throws Exception {
        DepositService service = new DepositService(conn);
        DepositException e = catchThrowableOfType(DepositException.class,
                () -> service.deposit("99999999999999", 10_000, LocalDate.of(2026, 12, 9)));
        assertThat(e.code()).isEqualTo("E100");
    }
}
