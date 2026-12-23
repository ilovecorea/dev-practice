package com.example.it;

import java.io.File;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.datasource.SingleConnectionDataSource;
import org.testcontainers.oracle.OracleContainer;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * 통합 테스트가 함께 쓰는 실행 환경.
 * Oracle DB 하나에 수신(DEPOSIT), 여신(LOAN), 고객 원장(CUST) 사용자를 만들고,
 * 세 앱을 같은 JVM에서 서로 다른 포트로 실행한다. 처음 쓸 때 한 번만 시작한다.
 * DB 는 두 방식 가운데 하나로 준비한다.
 * <ul>
 * <li>환경 변수 ORACLE_URL 이 있으면 이미 떠 있는 로컬 Oracle 19c 컨테이너(기본 loan-oracle, ORACLE_CONTAINER 로 바꾼다)에 접속한다.
 *     실습용 DB 사용자를 지우고 db 폴더의 SQL 로 다시 만든다. 예: ORACLE_URL=jdbc:oracle:thin:@//localhost:1561/ORCLPDB1</li>
 * <li>없으면 Testcontainers 로 Oracle AI Database 26ai Free 컨테이너를 띄운다.
 *     19c 이미지는 직접 빌드해야 해서 공개 저장소의 CI 는 이 방식으로 실행한다.</li>
 * </ul>
 */
final class LoanSystems {

    /** 앱 응답과 같은 모양: HTTP 상태 코드와 JSON 본문. */
    record Response(int status, JsonNode body) {
    }

    /** 로컬 19c 에 접속할 JDBC 주소. 없으면 Testcontainers 를 쓴다. */
    private static final String LOCAL_URL = System.getenv("ORACLE_URL");
    private static final String LOCAL_CONTAINER = System.getenv().getOrDefault("ORACLE_CONTAINER", "loan-oracle");

    static final OracleContainer ORACLE = LOCAL_URL == null
            ? new OracleContainer("gvenzl/oracle-free:23.26.4-slim-faststart").withStartupTimeout(Duration.ofMinutes(3))
            : null;

    private static final String JDBC_URL;

    static final String DEPOSIT;
    static final String LOAN;
    static final String CUSTOMER;

    private static final JsonMapper JSON = JsonMapper.builder().build();
    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();

    static {
        if (ORACLE == null) {
            JDBC_URL = LOCAL_URL;
        } else {
            ORACLE.start();
            JDBC_URL = ORACLE.getJdbcUrl();
        }
        try {
            createSchema();
        } catch (IOException | SQLException | InterruptedException e) {
            throw new IllegalStateException("스키마 생성 실패", e);
        }
        int depositPort = freePort();
        int loanPort = freePort();
        int customerPort = freePort();
        DEPOSIT = "http://localhost:" + depositPort;
        LOAN = "http://localhost:" + loanPort;
        CUSTOMER = "http://localhost:" + customerPort;

        // 세 앱의 jar에는 같은 경로의 application.yaml이 들어 있어, 한 JVM에서는 어느 앱의 설정이 읽힐지 정할 수 없다.
        // 그래서 설정 파일을 읽지 않게 하고(spring.config.name), 필요한 값을 모두 명령행 인자로 넘긴다.
        start(com.example.deposit.DepositApplication.class, depositPort, "deposit", "deposit123");
        start(com.example.customer.CustomerApplication.class, customerPort, "cust", "cust123",
                "--real-name.enc-key=" + randomKey(), "--real-name.hash-key=" + randomKey());
        // 응답 시간 초과를 빨리 확인하려고 여신 앱의 읽기 시간 제한을 2초로 줄인다(앱 기본값은 5초).
        start(com.example.loanapp.LoanApplication.class, loanPort, "loan", "loan123",
                "--spring.http.clients.read-timeout=2s");
    }

    private LoanSystems() {
    }

    private static void start(Class<?> app, int port, String user, String password, String... extra) {
        Map<String, String> props = new LinkedHashMap<>();
        for (String a : List.of(
                "--spring.config.name=integration-test-none",
                "--spring.main.banner-mode=off",
                "--server.port=" + port,
                "--spring.datasource.url=" + JDBC_URL,
                "--spring.datasource.username=" + user,
                "--spring.datasource.password=" + password,
                "--spring.http.clients.connect-timeout=2s",
                "--spring.http.clients.read-timeout=5s",
                "--deposit.base-url=" + DEPOSIT,
                "--loan.base-url=" + LOAN,
                "--customer.base-url=" + CUSTOMER,
                "--closing.check-predecessors=true")) {
            put(props, a);
        }
        // 같은 이름을 두 번 넘기면 값이 쉼표로 이어지므로, 앱마다 바꿀 값은 덮어쓴다.
        for (String a : extra) {
            put(props, a);
        }
        String[] args = props.entrySet().stream().map(e -> e.getKey() + "=" + e.getValue()).toArray(String[]::new);
        new SpringApplicationBuilder(app).run(args);
    }

    private static void put(Map<String, String> props, String arg) {
        int i = arg.indexOf('=');
        props.put(arg.substring(0, i), arg.substring(i + 1));
    }

    /** db 폴더의 테이블 생성 SQL을 1~7편에서 실행한 순서대로 실행한다. 확인용 조회 SQL과 데이터 적재 SQL은 뺀다. */
    private static void createSchema() throws IOException, SQLException, InterruptedException {
        if (ORACLE == null) {
            // 로컬 19c: 앞선 실행이나 실습이 남긴 사용자를 지우고, README 와 같이 컨테이너 안의 sqlplus 로 사용자를 만든다.
            sysdba("00_drop_users.sql", true);
            for (String f : List.of("01_create_user.sql", "04_create_deposit_user.sql", "17_create_customer_user.sql")) {
                sysdba(f, false);
            }
        } else {
            // Testcontainers: JDBC 주소가 PDB(FREEPDB1)를 가리키므로 ALTER SESSION 줄을 빼고 SYSTEM 으로 실행한다.
            run("system", ORACLE.getPassword(), "01_create_user.sql", "04_create_deposit_user.sql",
                    "17_create_customer_user.sql");
        }
        run("loan", "loan123", "02_create_loan_tables.sql", "06_create_repayment_table.sql",
                "10_create_collateral_table.sql", "14_create_setoff_tables.sql",
                "22_create_customer_change_tables.sql", "29_create_transfer_outbox_tables.sql",
                "35_create_loan_closing_tables.sql");
        run("deposit", "deposit123", "05_create_deposit_tables.sql", "09_create_pledge_table.sql",
                "13_create_hold_table.sql", "22_create_customer_change_tables.sql",
                "28_create_request_table.sql", "33_widen_ref_no.sql", "34_create_deposit_closing_tables.sql");
        run("cust", "cust123", "18_create_customer_tables.sql");
    }

    /**
     * 로컬 19c 컨테이너 안의 sqlplus 로 db 폴더의 SQL 파일을 sysdba 로 실행한다.
     * allowOra 가 true 이면 ORA- 메시지가 있어도 실패로 보지 않는다(없는 사용자를 지울 때의 ORA-01918).
     */
    private static void sysdba(String file, boolean allowOra) throws IOException, InterruptedException {
        Process p = new ProcessBuilder("docker", "exec", "-i", LOCAL_CONTAINER, "sqlplus", "-s", "/", "as", "sysdba")
                .redirectInput(new File("../db/" + file))
                .redirectErrorStream(true)
                .start();
        String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        int code = p.waitFor();
        if (code != 0 || (!allowOra && out.contains("ORA-")) || out.contains("SP2-")) {
            throw new IllegalStateException("실행 실패: " + file + "\n" + out);
        }
    }

    private static void run(String user, String password, String... files) throws IOException, SQLException {
        try (Connection conn = DriverManager.getConnection(JDBC_URL, user, password);
             Statement st = conn.createStatement()) {
            for (String file : files) {
                for (String sql : statements(Path.of("..", "db", file))) {
                    st.execute(sql);
                }
            }
        }
    }

    /** SQL*Plus용 파일을 JDBC로 실행할 문장으로 나눈다. 주석, SET, COLUMN, ALTER SESSION 줄은 뺀다. */
    static List<String> statements(Path file) throws IOException {
        List<String> result = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        for (String line : Files.readAllLines(file)) {
            String t = line.strip();
            if (t.isEmpty() || t.startsWith("--") || t.startsWith("SET ") || t.startsWith("COLUMN ")
                    || t.startsWith("ALTER SESSION")) {
                continue;
            }
            sb.append(line).append('\n');
            if (t.endsWith(";")) {
                String sql = sb.toString().strip();
                result.add(sql.substring(0, sql.length() - 1));
                sb.setLength(0);
            }
        }
        return result;
    }

    /** 앱과 같은 사용자로 DB를 직접 조회할 때 쓴다. */
    static JdbcClient db(String user, String password) {
        return JdbcClient.create(new SingleConnectionDataSource(JDBC_URL, user, password, true));
    }

    static Connection connect(String user, String password) throws SQLException {
        return DriverManager.getConnection(JDBC_URL, user, password);
    }

    static Response get(String url) {
        return send(HttpRequest.newBuilder(URI.create(url)).GET());
    }

    static Response post(String url, Object body) {
        return send(HttpRequest.newBuilder(URI.create(url))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body == null ? "" : JSON.writeValueAsString(body))));
    }

    static Response put(String url, Object body) {
        return send(HttpRequest.newBuilder(URI.create(url))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(JSON.writeValueAsString(body))));
    }

    private static Response send(HttpRequest.Builder builder) {
        try {
            HttpResponse<String> res = HTTP.send(builder.timeout(Duration.ofSeconds(30)).build(),
                    HttpResponse.BodyHandlers.ofString());
            String text = res.body();
            JsonNode node = text == null || text.isBlank() ? JSON.nullNode() : JSON.readTree(text);
            return new Response(res.statusCode(), node);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
    }

    private static int freePort() {
        try (ServerSocket s = new ServerSocket(0)) {
            return s.getLocalPort();
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    /** 테스트마다 새로 만드는 32바이트 키. 실습용 customer-keys.env 와 따로 쓴다. */
    private static String randomKey() {
        byte[] key = new byte[32];
        new SecureRandom().nextBytes(key);
        return Base64.getEncoder().encodeToString(key);
    }
}
