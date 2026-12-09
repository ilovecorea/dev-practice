package com.example.deposit;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;

/** 클래스패스의 SQL 파일을 문장 단위로 실행한다. :mask_key 는 바인드 변수로 넘긴다. */
final class SqlScript {

    private SqlScript() {
    }

    /** 세미콜론으로 나눈 문장을 차례로 실행한다. "--" 로 시작하는 줄은 주석이라 뺀다. */
    static void run(Connection conn, String resource, String maskKey) throws IOException, SQLException {
        String text;
        try (InputStream in = SqlScript.class.getResourceAsStream(resource)) {
            text = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
        List<String> lines = text.lines().filter(l -> !l.strip().startsWith("--")).toList();
        String[] statements = String.join("\n", lines).split(";");
        for (String sql : Arrays.stream(statements).map(String::strip).filter(s -> !s.isEmpty()).toList()) {
            // 키를 SQL 글자에 이어 붙이지 않고 바인드 변수로 넘긴다.
            boolean hasKey = sql.contains(":mask_key");
            try (PreparedStatement ps = conn.prepareStatement(sql.replace(":mask_key", "?"))) {
                if (hasKey) {
                    ps.setString(1, maskKey);
                }
                ps.executeUpdate();
            }
        }
    }

    /** PL/SQL 블록이 있는 파일을 실행한다. 문장은 "/" 만 있는 줄로 나눈다. */
    static void runBlocks(Connection conn, String resource) throws IOException, SQLException {
        String text;
        try (InputStream in = SqlScript.class.getResourceAsStream(resource)) {
            text = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
        StringBuilder block = new StringBuilder();
        for (String line : text.lines().toList()) {
            if (line.strip().equals("/")) {
                try (var st = conn.createStatement()) {
                    st.execute(block.toString());
                }
                block.setLength(0);
            } else if (!(block.isEmpty() && line.strip().startsWith("--"))) {
                block.append(line).append('\n');
            }
        }
    }
}
