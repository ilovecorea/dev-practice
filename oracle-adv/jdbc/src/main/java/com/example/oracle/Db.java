package com.example.oracle;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** 실습 계정으로 접속하고, 세션 통계를 읽는 도우미. */
final class Db {
    // 1편에서 만든 컨테이너의 PDB에 서비스 이름으로 접속한다. 호스트 포트 1523이 컨테이너의 1521로 이어진다.
    static final String URL = "jdbc:oracle:thin:@//localhost:1523/ORCLPDB1";
    static final String USER = "bank";
    static final String PASSWORD = "Bank_123";

    private Db() {
    }

    static Connection connect() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    /** 현재 세션의 통계 값(V$MYSTAT)을 이름으로 읽는다. 9편의 조회 권한이 필요하다. */
    static long stat(Connection c, String name) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "select s.value from v$mystat s join v$statname n on n.statistic# = s.statistic# where n.name = ?")) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        }
    }
}
