package com.example.deposit;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

public class DbCheck {

    public static void main(String[] args) throws Exception {
        String url = System.getenv().getOrDefault("DB_URL", "jdbc:oracle:thin:@//localhost:1521/FREEPDB1");
        String user = System.getenv().getOrDefault("DB_USER", "deposit");
        String password = System.getenv().getOrDefault("DB_PASSWORD", "deposit123");

        try (Connection conn = DriverManager.getConnection(url, user, password);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(
                     "SELECT USER, SYS_CONTEXT('USERENV', 'CON_NAME'), SYSDATE FROM DUAL")) {
            var meta = conn.getMetaData();
            System.out.println("Java     : " + Runtime.version());
            System.out.println("DB       : " + meta.getDatabaseProductVersion().lines().findFirst().orElse(""));
            System.out.println("Driver   : " + meta.getDriverName() + " " + meta.getDriverVersion());
            rs.next();
            System.out.println("User     : " + rs.getString(1));
            System.out.println("Container: " + rs.getString(2));
            System.out.println("Sysdate  : " + rs.getTimestamp(3));
        }
    }
}
