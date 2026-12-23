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
 * DB 는 두 방식 가운데 하나로 준비한다.
 * <ul>
 * <li>환경 변수 ORACLE_URL 이 있으면 이미 떠 있는 로컬 Oracle 19c 컨테이너(기본 inner-oracle, ORACLE_CONTAINER 로 바꾼다)에 접속한다.
 *     실습 사용자를 지우고 db 폴더의 SQL 로 다시 만든다. 예: ORACLE_URL=jdbc:oracle:thin:@localhost:1571/ORCLPDB1</li>
 * <li>없으면 Testcontainers 로 Oracle AI Database 26ai Free 컨테이너를 띄우고 ARCHIVELOG 모드로 바꾼다.
 *     19c 이미지는 직접 빌드해야 해서 공개 저장소의 CI 는 이 방식으로 실행한다.</li>
 * </ul>
 * 어느 방식이든 db 폴더의 SQL을 README와 같은 순서로 실행하고,
 * 계정계 앱 세 벌(기본, 조회 전용 DB, 캐시), MCI 앱, 채널계 앱을 같은 JVM에서 서로 다른 포트로 실행한다.
 * 계정계 앱의 시각은 2026-12-17 10:00 으로 고정한다.
 */
final class InnerSystems {

    record Response(int status, JsonNode body) {
    }

    /** 로컬 19c 에 접속할 JDBC 주소. 없으면 Testcontainers 를 쓴다. */
    private static final String LOCAL_URL = System.getenv("ORACLE_URL");
    private static final String LOCAL_CONTAINER = System.getenv().getOrDefault("ORACLE_CONTAINER", "inner-oracle");

    static final OracleContainer ORACLE = LOCAL_URL == null
            ? new OracleContainer("gvenzl/oracle-free:23.26.4-slim-faststart").withStartupTimeout(Duration.ofMinutes(3))
            : null;

    private static final String JDBC_URL;
    /** 원장 테이블이 있는 PDB 의 서비스 이름. 19c 는 ORCLPDB1, 26ai Free 는 FREEPDB1. */
    private static final String PDB;

    static final String CORE;
    static final String CORE_REPLICA;
    static final String CORE_CACHE;
    static final String MCI;
    static final String CHANNEL;

    private static final JsonMapper JSON = JsonMapper.builder().build();
    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();

    static {
        if (ORACLE == null) {
            JDBC_URL = LOCAL_URL;
            java.util.regex.Matcher m = java.util.regex.Pattern.compile("@(?://)?([^/]+)/(.+)$").matcher(LOCAL_URL);
            if (!m.find()) {
                throw new IllegalStateException("ORACLE_URL 은 jdbc:oracle:thin:@호스트:포트/서비스 꼴이어야 합니다: " + LOCAL_URL);
            }
            PDB = m.group(2).toUpperCase();
            System.setProperty("inner.db.host", m.group(1));
            System.setProperty("inner.db.pdb", PDB);
            System.setProperty("inner.db.cdb", System.getenv().getOrDefault("ORACLE_CDB", "ORCLCDB"));
        } else {
            ORACLE.start();
            JDBC_URL = ORACLE.getJdbcUrl();
            PDB = "FREEPDB1";
            System.setProperty("inner.db.host", ORACLE.getHost() + ":" + ORACLE.getOraclePort());
            System.setProperty("inner.db.pdb", PDB);
            System.setProperty("inner.db.cdb", "FREE");
        }
        try {
            prepareDb();
        } catch (Exception e) {
            throw new IllegalStateException("DB 준비 실패", e);
        }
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
        String db = "--spring.datasource.url=" + JDBC_URL;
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
        if (ORACLE == null) {
            // 로컬 19c 는 compose 의 ENABLE_ARCHIVELOG 로 이미 ARCHIVELOG 모드다. 앞선 실행이 남긴 사용자를 지우고 처음부터 만든다.
            exec("sqlplus -s / as sysdba < /tmp/db/00_drop_users.sql", true);
        } else {
            exec("sqlplus -s / as sysdba <<'EOF'\nshutdown immediate\nstartup mount\nalter database archivelog;\nalter database open;\n"
                    + "alter pluggable database all open;\nEOF");
            ORACLE.copyFileToContainer(MountableFile.forHostPath("../db"), "/tmp/db-src");
            // db 폴더의 SQL 은 19c 의 PDB 이름(ORCLPDB1)으로 적혀 있다. 26ai Free 에서는 FREEPDB1 로 바꿔 /tmp/db 에 둔다.
            exec("mkdir -p /tmp/db && for f in /tmp/db-src/*.sql; do sed 's/ORCLPDB1/FREEPDB1/g' \"$f\" > /tmp/db/${f##*/}; done");
        }
        exec("sqlplus -s / as sysdba < /tmp/db/01_create_users.sql");
        sql("core/core123", "02_core.sql", "03_core_data.sql");
        sql("info/info123", "04_info.sql");
        sql("core/core123", "05_grants.sql");
        sql("replica/replica123", "06_replica.sql");
        // 테스트에서는 조회 전용 DB 를 손으로 새로 고친다. 20초마다 도는 작업은 멈춘다.
        // 작업은 만들자마자 한 번 실행된다. 실행 중에 멈추면 ORA-27478 이 나므로 force 로 멈춘다.
        exec("echo \"exec dbms_scheduler.disable('REFRESH_REPLICA', force => true)\" | sqlplus -s replica/replica123@localhost:1521/" + PDB);
    }

    static void sql(String user, String... files) throws Exception {
        for (String f : files) {
            exec("NLS_LANG=AMERICAN_AMERICA.AL32UTF8 sqlplus -s " + user + "@localhost:1521/" + PDB + " < /tmp/db/" + f);
        }
    }

    private static void exec(String script) throws IOException, InterruptedException {
        exec(script, false);
    }

    /**
     * 컨테이너 안에서 bash 스크립트를 실행한다. 로컬 19c 방식이면 docker exec 로 실행하고,
     * 처음 부를 때 db 폴더를 컨테이너의 /tmp/db 로 복사한다. allowOra 가 true 이면 ORA- 메시지가 있어도 실패로 보지 않는다.
     */
    private static void exec(String script, boolean allowOra) throws IOException, InterruptedException {
        int code;
        String out;
        if (ORACLE == null) {
            copyDbToLocal();
            Process p = new ProcessBuilder("docker", "exec", "-i", LOCAL_CONTAINER, "bash", "-c", script)
                    .redirectErrorStream(true).start();
            p.getOutputStream().close();
            out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            code = p.waitFor();
        } else {
            Container.ExecResult r = ORACLE.execInContainer("bash", "-c", script);
            out = r.getStdout() + r.getStderr();
            code = r.getExitCode();
        }
        if (code != 0 || (!allowOra && out.contains("ORA-")) || out.contains("SP2-")) {
            throw new IllegalStateException("실행 실패: " + script + "\n" + out);
        }
    }

    private static boolean dbCopied;

    private static void copyDbToLocal() throws IOException, InterruptedException {
        if (dbCopied) {
            return;
        }
        dbCopied = true;
        run("docker", "exec", "-u", "0", LOCAL_CONTAINER, "rm", "-rf", "/tmp/db");
        run("docker", "cp", "../db", LOCAL_CONTAINER + ":/tmp/db");
        run("docker", "exec", "-u", "0", LOCAL_CONTAINER, "chmod", "-R", "a+rX", "/tmp/db");
    }

    private static void run(String... cmd) throws IOException, InterruptedException {
        Process p = new ProcessBuilder(cmd).redirectErrorStream(true).start();
        String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        if (p.waitFor() != 0) {
            throw new IllegalStateException("실행 실패: " + String.join(" ", cmd) + "\n" + out);
        }
    }

    /** 사용자마다 연결 하나를 만들어 다시 쓴다. 부를 때마다 새로 열면 닫히지 않은 연결이 쌓여 ORA-12516 이 난다. */
    private static final Map<String, JdbcClient> CLIENTS = new ConcurrentHashMap<>();

    static JdbcClient db(String user, String password) {
        return CLIENTS.computeIfAbsent(user, u -> {
            try {
                Connection c = DriverManager.getConnection(JDBC_URL, u, password);
                return JdbcClient.create(new SingleConnectionDataSource(c, true));
            } catch (SQLException e) {
                throw new IllegalStateException(e);
            }
        });
    }

    static Connection connect(String user, String password) throws SQLException {
        return DriverManager.getConnection(JDBC_URL, user, password);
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
