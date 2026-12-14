package com.example.oracle;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/** 잔액을 음수로 만드는 UPDATE를 실행해, SQLException에서 Oracle 오류 번호와 메시지를 꺼낸다. */
public class ErrorCode {
    public static void main(String[] args) throws Exception {
        try (Connection c = Db.connect()) {
            c.setAutoCommit(false);
            try (PreparedStatement ps = c.prepareStatement(
                    "update account set balance = balance - ? where account_no = ?")) {
                ps.setLong(1, 3_000_000L); // 잔액 2,680,000원보다 큰 금액
                ps.setString(2, "110-000001");
                ps.executeUpdate();
            } catch (SQLException e) {
                // getErrorCode()는 ORA- 뒤의 번호, getSQLState()는 SQL 표준의 상태 코드다.
                System.out.println("errorCode : " + e.getErrorCode());
                System.out.println("SQLState  : " + e.getSQLState());
                System.out.println("message   : " + e.getMessage().lines().findFirst().orElse(""));
                System.out.println("class     : " + e.getClass().getName());
                if (e.getErrorCode() == 2290) {
                    System.out.println("-> 잔액 부족: 업무 오류로 바꿔 화면에 알린다.");
                }
            }
            c.rollback();
        }
    }
}
