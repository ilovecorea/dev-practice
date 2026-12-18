package com.example.inner.it;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.net.ServerSocket;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.datasource.SingleConnectionDataSource;
import org.testcontainers.containers.Container;
import org.testcontainers.oracle.OracleContainer;
import org.testcontainers.utility.MountableFile;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * 통합 테스트가 함께 쓰는 실행 환경. 처음 쓸 때 한 번만 시작한다.
 * Oracle 컨테이너를 ARCHIVELOG 모드로 바꾼 뒤 db 폴더의 SQL을 README와 같은 순서로 실행하고,
 * 계정계 앱 세 벌(기본, 조회 전용 DB, 캐시), MCI 앱, 채널계 앱을 같은 JVM에서 서로 다른 포트로 실행한다.
 * 계정계 앱의 시각은 2026-12-17 10:00 으로 고정한다.
 */
final class InnerSystems {

    record Response(int status, JsonNode body) {
    }

    static final OracleContainer ORACLE =
            new OracleContainer("gvenzl/oracle-free:23.26.4-slim-faststart")
                    .withStartupTimeout(Duration.ofMinutes(3));

    static final String CORE;
    static final String CORE_REPLICA;
    static final String CORE_CACHE;
    static final String MCI;
    static final String CHANNEL;

    private static final JsonMapper JSON = JsonMapper.builder().build();
    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();

    static {
        ORACLE.start();
        try {
            prepareDb();
        } catch (Exception e) {
            throw new IllegalStateException("DB 준비 실패", e);
        }
        System.setProperty("inner.db.host", ORACLE.getHost() + ":" + ORACLE.getOraclePort());
        int core = freePort();
        int replica = freePort();
        int cache = freePort();
        int mci = freePort();
        int channel = freePort();
        CORE = "http://localhost:" + core;
        CORE_REPLICA = "http://localhost:" + replica;
        CORE_CACHE = "http://localhost:" + cache;
        MCI = "http://localhost:" + mci;
        CHANNEL = "http://localhost:" + channel;
        // 앱마다 jar 에 같은 경로의 application.yml 이 들어 있어, 한 JVM에서는 설정 파일을 읽지 않게 하고 값을 인자로 넘긴다.
        String db = "--spring.datasource.url=" + ORACLE.getJdbcUrl();
        startCore(core, db);
        startCore(replica, db, "--inner.read.source=replica");
        startCore(cache, db, "--inner.read.cache=true", "--inner.read.evict-on-write=false");
        // MCI와 채널계는 DB를 쓰지 않는다. 같은 JVM에 계정계의 JDBC가 함께 올라와 있으므로 DataSource 자동 구성을 끈다.
        String noDb = "--spring.autoconfigure.exclude=org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration";
        start(com.example.inner.mci.MciApplication.class, mci, noDb,
                "--inner.mci.channels=BR,IB,MB,CC",
                "--inner.mci.routes.BAL=core", "--inner.mci.routes.HIS=core", "--inner.mci.routes.TRF=core",
                "--inner.mci.routes.LON=loan",
                "--inner.mci.systems.core=" + CORE + "/tx",
                "--inner.mci.systems.loan=http://localhost:" + freePort() + "/tx");
        start(com.example.inner.channel.ChannelApplication.class, channel, noDb,
                "--inner.channel=IB", "--inner.mci-url=" + MCI + "/mci");
    }

    private InnerSystems() {
    }

    private static void startCore(int port, String... extra) {
        String[] args = new String[extra.length + 6];
        args[0] = "--spring.datasource.username=core";
        args[1] = "--spring.datasource.password=core123";
        args[2] = "--inner.now=2026-12-17T10:00:00";
        args[3] = "--spring.cache.cache-names=balance";
        args[4] = "--spring.cache.caffeine.spec=expireAfterWrite=30s";
        args[5] = "--spring.application.name=core-" + port;
        System.arraycopy(extra, 0, args, 6, extra.length);
        start(com.example.inner.core.CoreApplication.class, port, args);
    }

    private static void start(Class<?> app, int port, String... extra) {
        String[] base = {"--spring.config.name=integration-test-none", "--spring.main.banner-mode=off", "--server.port=" + port};
        String[] args = new String[base.length + extra.length];
        System.arraycopy(base, 0, args, 0, base.length);
        System.arraycopy(extra, 0, args, base.length, extra.length);
        new SpringApplicationBuilder(app).run(args);
    }

    /** README 의 DB 준비 단계를 컨테이너 안의 sqlplus 로 그대로 실행한다. */
    private static void prepareDb() throws Exception {
        exec("sqlplus -s / as sysdba <<'EOF'\nshutdown immediate\nstartup mount\nalter database archivelog;\nalter database open;\n"
                + "alter pluggable database all open;\nEOF");
        ORACLE.copyFileToContainer(MountableFile.forHostPath("../db"), "/tmp/db");
        exec("sqlplus -s / as sysdba < /tmp/db/01_create_users.sql");
        sql("core/core123", "02_core.sql", "03_core_data.sql");
        sql("info/info123", "04_info.sql");
        sql("core/core123", "05_grants.sql");
        sql("replica/replica123", "06_replica.sql");
        // 테스트에서는 조회 전용 DB 를 손으로 새로 고친다. 20초마다 도는 작업은 멈춘다.
        // 작업은 만들자마자 한 번 실행된다. 실행 중에 멈추면 ORA-27478 이 나므로 force 로 멈춘다.
        exec("echo \"exec dbms_scheduler.disable('REFRESH_REPLICA', force => true)\" | sqlplus -s replica/replica123@localhost:1521/FREEPDB1");
    }

    static void sql(String user, String... files) throws Exception {
        for (String f : files) {
            exec("NLS_LANG=AMERICAN_AMERICA.AL32UTF8 sqlplus -s " + user + "@localhost:1521/FREEPDB1 < /tmp/db/" + f);
        }
    }

    private static void exec(String script) throws IOException, InterruptedException {
        Container.ExecResult r = ORACLE.execInContainer("bash", "-c", script);
        String out = r.getStdout() + r.getStderr();
        if (r.getExitCode() != 0 || out.contains("ORA-") || out.contains("SP2-")) {
            throw new IllegalStateException("실행 실패: " + script + "\n" + out);
        }
    }

    /** 사용자마다 연결 하나를 만들어 다시 쓴다. 부를 때마다 새로 열면 닫히지 않은 연결이 쌓여 ORA-12516 이 난다. */
    private static final Map<String, JdbcClient> CLIENTS = new ConcurrentHashMap<>();

    static JdbcClient db(String user, String password) {
        return CLIENTS.computeIfAbsent(user, u -> {
            try {
                Connection c = DriverManager.getConnection(ORACLE.getJdbcUrl(), u, password);
                return JdbcClient.create(new SingleConnectionDataSource(c, true));
            } catch (SQLException e) {
                throw new IllegalStateException(e);
            }
        });
    }

    static Connection connect(String user, String password) throws SQLException {
        return DriverManager.getConnection(ORACLE.getJdbcUrl(), user, password);
    }

    static Response post(String url, Object body, String... headers) {
        try {
            HttpRequest.Builder b = HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(10))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(JSON.writeValueAsString(body)));
            for (int i = 0; i < headers.length; i += 2) {
                b.header(headers[i], headers[i + 1]);
            }
            HttpResponse<String> r = HTTP.send(b.build(), HttpResponse.BodyHandlers.ofString());
            return new Response(r.statusCode(), JSON.readTree(r.body()));
        } catch (IOException | InterruptedException e) {
            throw new IllegalStateException(e);
        }
    }

    static Response get(String url, String... headers) {
        try {
            HttpRequest.Builder b = HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(10)).GET();
            for (int i = 0; i < headers.length; i += 2) {
                b.header(headers[i], headers[i + 1]);
            }
            HttpResponse<String> r = HTTP.send(b.build(), HttpResponse.BodyHandlers.ofString());
            return new Response(r.statusCode(), JSON.readTree(r.body()));
        } catch (IOException | InterruptedException e) {
            throw new IllegalStateException(e);
        }
    }

    /** 공통 헤더를 붙인 거래 요청. */
    static Map<String, Object> tx(String txCode, String channel, Map<String, Object> body) {
        return Map.of("header", Map.of("txCode", txCode, "channel", channel, "guid", "IT-" + System.nanoTime(), "userId", "IT"),
                "body", body);
    }

    /** 정보계 배치를 실행하고 표준 출력을 돌려준다. */
    static synchronized String batch(String... args) {
        PrintStream original = System.out;
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        System.setOut(new PrintStream(buf, true, StandardCharsets.UTF_8));
        try {
            com.example.inner.info.Main.run(args);
        } catch (Exception e) {
            throw new IllegalStateException(buf.toString(StandardCharsets.UTF_8), e);
        } finally {
            System.setOut(original);
        }
        String out = buf.toString(StandardCharsets.UTF_8);
        original.print(out);
        return out;
    }

    /** 테스트마다 겹치지 않는 계좌를 만든다. */
    static String account(String acctNo, String status, long balance) {
        db("core", "core123").sql("""
                INSERT INTO account (acct_no, cust_id, cust_name, rrn, product_cd, status, balance, open_dt)
                VALUES (?, 'C900000000', '시험계좌', '000101-3000000', 'D001', ?, ?, '20261201')""")
                .params(acctNo, status, balance).update();
        return acctNo;
    }

    static long balance(String acctNo) {
        return db("core", "core123").sql("SELECT balance FROM account WHERE acct_no = ?").param(acctNo).query(Long.class).single();
    }

    private static int freePort() {
        try (ServerSocket s = new ServerSocket(0)) {
            return s.getLocalPort();
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }
}
