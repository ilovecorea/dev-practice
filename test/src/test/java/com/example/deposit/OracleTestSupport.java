package com.example.deposit;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Duration;
import org.testcontainers.oracle.OracleContainer;

/**
 * 통합 테스트가 함께 쓰는 Oracle DB.
 * DB는 두 방식 가운데 하나로 준비한다.
 * <ul>
 * <li>환경 변수 ORACLE_URL 이 있으면 이미 떠 있는 Oracle(로컬 19c 컨테이너나 개발 DB)에 접속한다.
 *     계정은 ORACLE_USER, ORACLE_PASSWORD 로 받고, 없으면 test/test 를 쓴다.
 *     예: ORACLE_URL=jdbc:oracle:thin:@//localhost:1541/ORCLPDB1</li>
 * <li>없으면 Testcontainers로 Oracle AI Database 26ai Free 컨테이너를 띄운다.
 *     JVM이 이 클래스를 처음 초기화할 때 한 번 시작하고, 테스트 JVM이 끝나면 Testcontainers가 정리한다.
 *     19c 이미지는 직접 빌드해야 해서 공개 저장소의 CI는 이 방식으로 실행한다.</li>
 * </ul>
 */
abstract class OracleTestSupport {

    /** 이미 떠 있는 Oracle의 JDBC 주소. 없으면 Testcontainers를 쓴다. */
    private static final String LOCAL_URL = System.getenv("ORACLE_URL");
    private static final String LOCAL_USER = System.getenv().getOrDefault("ORACLE_USER", "test");
    private static final String LOCAL_PASSWORD = System.getenv().getOrDefault("ORACLE_PASSWORD", "test");

    static final OracleContainer ORACLE = LOCAL_URL == null
            ? new OracleContainer("gvenzl/oracle-free:23.26.4-slim-faststart")
                    // 실행 환경의 부하가 높으면 DB 준비에 60초(기본값)보다 오래 걸릴 수 있어 3분까지 기다린다.
                    .withStartupTimeout(Duration.ofMinutes(3))
            : null;

    // 테스트 클래스마다 컨테이너를 새로 띄우면 느리므로, 모든 통합 테스트가 컨테이너 하나를 함께 쓴다.
    // 이미 떠 있는 DB를 쓰면, 새 컨테이너와 같은 상태에서 시작하도록 앞선 실행이 남긴 객체를 한 번 지운다.
    static {
        if (ORACLE != null) {
            ORACLE.start();
        } else {
            try (Connection conn = connect()) {
                clearSchema(conn);
            } catch (SQLException e) {
                throw new IllegalStateException("스키마 정리 실패: " + LOCAL_URL, e);
            }
        }
    }

    /** 접속할 DB의 주소와 계정으로 연결한다. Testcontainers의 포트는 실행할 때마다 달라진다. */
    static Connection connect() throws SQLException {
        if (ORACLE == null) {
            return DriverManager.getConnection(LOCAL_URL, LOCAL_USER, LOCAL_PASSWORD);
        }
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

    /**
     * 접속한 사용자의 테이블, 시퀀스, 프로시저를 모두 지운다. 테스트 전용 사용자에만 쓴다.
     * 식별 컬럼이 만든 시퀀스(ISEQ$$_)는 테이블과 함께 지워지므로 따로 지우지 않는다.
     */
    private static void clearSchema(Connection conn) throws SQLException {
        try (Statement st = conn.createStatement()) {
            st.execute("""
                    BEGIN
                        IF USER IN ('SYS', 'SYSTEM') THEN
                            RAISE_APPLICATION_ERROR(-20900, '테스트 전용 사용자로 접속해야 합니다: ' || USER);
                        END IF;
                        FOR t IN (SELECT table_name FROM user_tables WHERE dropped = 'NO') LOOP
                            EXECUTE IMMEDIATE 'DROP TABLE "' || t.table_name || '" CASCADE CONSTRAINTS PURGE';
                        END LOOP;
                        FOR s IN (SELECT sequence_name FROM user_sequences WHERE sequence_name NOT LIKE 'ISEQ$$%') LOOP
                            EXECUTE IMMEDIATE 'DROP SEQUENCE "' || s.sequence_name || '"';
                        END LOOP;
                        FOR p IN (SELECT object_name, object_type FROM user_objects
                                   WHERE object_type IN ('PROCEDURE', 'FUNCTION', 'VIEW')) LOOP
                            EXECUTE IMMEDIATE 'DROP ' || p.object_type || ' "' || p.object_name || '"';
                        END LOOP;
                    END;""");
        }
    }
}
