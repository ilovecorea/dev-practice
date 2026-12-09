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

    /** 실행할 시나리오 파일 이름. TD 는 정기예금, DD 는 입출금 예금이다. */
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

        // 시나리오 하나가 묶음 하나, 단계 하나가 테스트 하나다. 그래서 어느 단계에서 실패했는지 결과에 보인다.
        return SCENARIOS.stream().map(id -> {
            List<String[]> steps = read(id);
            // 시나리오 파일은 계좌를 별칭으로 부른다. 개설할 때 받은 실제 계좌번호를 별칭과 짝지어 둔다.
            Map<String, String> accounts = new HashMap<>();
            Stream<DynamicTest> tests = steps.stream().map(s -> DynamicTest.dynamicTest(
                    s[0] + ". " + s[1] + " " + s[3] + "원 (" + s[4] + ") → " + s[6],
                    () -> run(service, accounts, s)));
            return DynamicContainer.dynamicContainer(id, tests);
        });
    }

    /** 한 단계를 실행하고 기대 결과와 기대 잔액을 확인한다. */
    private void run(DepositService service, Map<String, String> accounts, String[] s) throws Exception {
        // 열 순서: 단계 번호, 동작, 계좌 별칭, 금액, 거래일, 기대 잔액, 기대 결과
        String action = s[1];
        String alias = s[2];
        long amount = Long.parseLong(s[3]);
        LocalDate date = LocalDate.parse(s[4]);
        long expectedBalance = Long.parseLong(s[5]);
        String expected = s[6];

        // 기대 결과가 "오류 E101"처럼 적혀 있으면 그 오류 코드가 나야 한다.
        if (expected.startsWith("오류 ")) {
            DepositException e = catchThrowableOfType(DepositException.class,
                    () -> execute(service, accounts, action, alias, amount, date));
            assertThat(e).as("오류가 나야 합니다").isNotNull();
            assertThat(e.code()).isEqualTo(expected.substring(3));
        } else {
            String result = execute(service, accounts, action, alias, amount, date);
            assertThat(result).isEqualTo(expected);
        }
        // 오류가 난 단계에서도 잔액이 바뀌지 않았는지 확인한다.
        assertThat(service.balance(accounts.get(alias))).as("잔액").isEqualTo(expectedBalance);
    }

    /** 시나리오 파일의 동작 이름을 서비스 호출로 바꿔 실행하고, 결과를 글자로 돌려준다. */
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
