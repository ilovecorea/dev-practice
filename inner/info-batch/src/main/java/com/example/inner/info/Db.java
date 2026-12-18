package com.example.inner.info;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * DB 접속. 주소는 시스템 속성 inner.db.host 또는 환경 변수 INNER_DB_HOST(기본 localhost:1571)로 바꿀 수 있다.
 * 계정계 쪽 추출 프로그램은 core 로, 정보계 쪽 적재 프로그램은 info 로 접속한다.
 */
final class Db {

    private Db() {
    }

    static Connection core() throws SQLException {
        return open("FREEPDB1", "core", "core123");
    }

    static Connection info() throws SQLException {
        return open("FREEPDB1", "info", "info123");
    }

    /** LogMiner 는 PDB 가 아니라 CDB 에 접속해 실행한다(7편). */
    static Connection cdc() throws SQLException {
        return open("FREE", "c##cdc", "cdc123");
    }

    private static String host() {
        return System.getProperty("inner.db.host", System.getenv().getOrDefault("INNER_DB_HOST", "localhost:1571"));
    }

    private static Connection open(String service, String user, String password) throws SQLException {
        Connection c = DriverManager.getConnection("jdbc:oracle:thin:@" + host() + "/" + service, user, password);
        c.setAutoCommit(false);
        return c;
    }
}
