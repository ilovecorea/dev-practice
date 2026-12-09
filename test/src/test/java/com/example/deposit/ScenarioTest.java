package com.example.deposit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.DynamicContainer;
import org.junit.jupiter.api.DynamicNode;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.TestFactory;

/** src/test/resources/scenario 의 시나리오 파일을 읽어 단계마다 테스트 하나로 실행한다. */
@Tag("scenario")
class ScenarioTest extends OracleTestSupport {

    private static final List<String> SCENARIOS = List.of("TD-01", "TD-02", "DD-01");

    @TestFactory
    Stream<DynamicNode> 업무_시나리오() throws Exception {
        Connection conn = connect();
        dropTables(conn, "tx_history", "account_map", "account", "customer");
        try (var st = conn.createStatement()) {
            st.execute("BEGIN EXECUTE IMMEDIATE 'DROP SEQUENCE acct_seq'; EXCEPTION WHEN OTHERS THEN NULL; END;");
        }
        SqlScript.run(conn, "/db/scenario-schema.sql", null);
        DepositService service = new DepositService(conn);

        return SCENARIOS.stream().map(id -> {
            List<String[]> steps = read(id);
            Map<String, String> accounts = new HashMap<>();
            Stream<DynamicTest> tests = steps.stream().map(s -> DynamicTest.dynamicTest(
                    s[0] + ". " + s[1] + " " + s[3] + "원 (" + s[4] + ") → " + s[6],
                    () -> run(service, accounts, s)));
            return DynamicContainer.dynamicContainer(id, tests);
        });
    }

    /** 한 단계를 실행하고 기대 결과와 기대 잔액을 확인한다. */
    private void run(DepositService service, Map<String, String> accounts, String[] s) throws Exception {
        String action = s[1];
        String alias = s[2];
        long amount = Long.parseLong(s[3]);
        LocalDate date = LocalDate.parse(s[4]);
        long expectedBalance = Long.parseLong(s[5]);
        String expected = s[6];

        if (expected.startsWith("오류 ")) {
            DepositException e = catchThrowableOfType(DepositException.class,
                    () -> execute(service, accounts, action, alias, amount, date));
            assertThat(e).as("오류가 나야 합니다").isNotNull();
            assertThat(e.code()).isEqualTo(expected.substring(3));
        } else {
            String result = execute(service, accounts, action, alias, amount, date);
            assertThat(result).isEqualTo(expected);
        }
        assertThat(service.balance(accounts.get(alias))).as("잔액").isEqualTo(expectedBalance);
    }

    private String execute(DepositService service, Map<String, String> accounts, String action, String alias,
                           long amount, LocalDate date) throws Exception {
        return switch (action) {
            case "개설_정기예금" -> {
                accounts.put(alias, service.open(1, "TDA", amount, new BigDecimal("0.035"), date));
                yield service.status(accounts.get(alias));
            }
            case "개설_입출금" -> {
                accounts.put(alias, service.open(1, "DDA", amount, new BigDecimal("0.001"), date));
                yield service.status(accounts.get(alias));
            }
            case "입금" -> {
                service.deposit(accounts.get(alias), amount, date);
                yield "정상";
            }
            case "출금" -> {
                service.withdraw(accounts.get(alias), amount, date);
                yield "정상";
            }
            case "해지" -> "지급 " + service.close(accounts.get(alias), date);
            case "상태확인" -> service.status(accounts.get(alias));
            default -> throw new IllegalArgumentException("정의되지 않은 동작: " + action);
        };
    }

    /** 시나리오 파일을 읽는다. # 으로 시작하는 줄은 설명이다. */
    private static List<String[]> read(String id) {
        try (InputStream in = ScenarioTest.class.getResourceAsStream("/scenario/" + id + ".csv")) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8).lines()
                    .filter(l -> !l.isBlank() && !l.startsWith("#"))
                    .map(l -> Stream.of(l.split(",")).map(String::strip).toArray(String[]::new))
                    .toList();
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }
}
