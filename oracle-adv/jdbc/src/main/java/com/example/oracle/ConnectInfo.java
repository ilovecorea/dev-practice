package com.example.oracle;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.Statement;

/** 접속한 뒤 드라이버와 데이터베이스의 버전, 자동 커밋과 페치 크기의 기본값을 출력한다. */
public class ConnectInfo {
    public static void main(String[] args) throws Exception {
        try (Connection c = Db.connect()) {
            DatabaseMetaData md = c.getMetaData();
            System.out.println("driver   : " + md.getDriverName() + " " + md.getDriverVersion());
            System.out.println("database : " + md.getDatabaseProductVersion().replace('\n', ' '));
            System.out.println("jdbc     : " + md.getJDBCMajorVersion() + "." + md.getJDBCMinorVersion());
            System.out.println("autoCommit default : " + c.getAutoCommit());
            try (Statement st = c.createStatement()) {
                System.out.println("fetchSize default  : " + st.getFetchSize());
                try (ResultSet rs = st.executeQuery(
                        "select sys_context('USERENV', 'CON_NAME'), sys_context('USERENV', 'SERVICE_NAME') from dual")) {
                    rs.next();
                    System.out.println("container : " + rs.getString(1) + ", service : " + rs.getString(2));
                }
            }
        }
    }
}
