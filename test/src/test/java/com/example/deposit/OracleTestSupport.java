package com.example.deposit;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Duration;
import org.testcontainers.oracle.OracleContainer;

/**
 * 통합 테스트가 함께 쓰는 Oracle 컨테이너.
 * JVM이 이 클래스를 처음 초기화할 때 한 번 시작하고, 테스트 JVM이 끝나면 Testcontainers가 정리한다.
 */
abstract class OracleTestSupport {

    static final OracleContainer ORACLE =
            new OracleContainer("gvenzl/oracle-free:23.26.4-slim-faststart")
                    // 실행 환경의 부하가 높으면 DB 준비에 60초(기본값)보다 오래 걸릴 수 있어 3분까지 기다린다.
                    .withStartupTimeout(Duration.ofMinutes(3));

    // 테스트 클래스마다 컨테이너를 새로 띄우면 느리므로, 모든 통합 테스트가 컨테이너 하나를 함께 쓴다.
    static {
        ORACLE.start();
    }

    /** 컨테이너가 알려 주는 주소와 계정으로 연결한다. 포트는 실행할 때마다 달라진다. */
    static Connection connect() throws SQLException {
        return DriverManager.getConnection(ORACLE.getJdbcUrl(), ORACLE.getUsername(), ORACLE.getPassword());
    }

    /** 테이블이 있으면 지운다. 테스트 클래스마다 자기 테이블을 새로 만들 때 쓴다. */
    static void dropTables(Connection conn, String... tables) throws SQLException {
        try (Statement st = conn.createStatement()) {
            for (String t : tables) {
                // ORA-00942(테이블 없음)만 무시하고, 다른 오류는 그대로 던진다.
                st.execute("BEGIN EXECUTE IMMEDIATE 'DROP TABLE " + t
                        + " CASCADE CONSTRAINTS PURGE'; EXCEPTION WHEN OTHERS THEN IF SQLCODE != -942 THEN RAISE; END IF; END;");
            }
        }
    }
}
