package com.example.deposit;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** 계좌 잔액을 DB에 저장하고 읽는다. */
public class AccountRepository {

    private final Connection conn;

    public AccountRepository(Connection conn) {
        this.conn = conn;
    }

    /** 계좌를 만들고 첫 잔액을 넣는다. */
    public void open(String accountNo, long balance) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO account (account_no, balance) VALUES (?, ?)")) {
            ps.setString(1, accountNo);
            ps.setLong(2, balance);
            ps.executeUpdate();
        }
    }

    /** 계좌의 잔액을 읽는다. 계좌가 없으면 예외를 던진다. */
    public long balance(String accountNo) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT balance FROM account WHERE account_no = ?")) {
            ps.setString(1, accountNo);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("계좌가 없습니다: " + accountNo);
                }
                return rs.getLong(1);
            }
        }
    }
}
