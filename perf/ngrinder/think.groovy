import static net.grinder.script.Grinder.grinder
import static org.junit.Assert.*
import static org.hamcrest.Matchers.*

import java.util.concurrent.ThreadLocalRandom

import net.grinder.script.GTest
import net.grinder.scriptengine.groovy.junit.GrinderRunner
import net.grinder.scriptengine.groovy.junit.annotation.BeforeProcess
import net.grinder.scriptengine.groovy.junit.annotation.BeforeThread
import net.grinder.scriptengine.groovy.junit.annotation.AfterThread
import org.junit.Test
import org.junit.runner.RunWith

import org.ngrinder.http.HTTPRequest
import org.ngrinder.http.HTTPRequestControl
import org.ngrinder.http.HTTPResponse

// 잔액 조회와 이체를 정한 비율로 섞어 호출하고, 거래 사이에 생각 시간만큼 쉰다.
// 테스트 설정의 파라미터(시스템 속성 param)로 "계좌 수,잔액 조회 비율(%),생각 시간(ms)"을 받는다(기본 "100000,70,0").
// 시간대별 백분위를 계산할 수 있게 요청마다 끝난 시각(ms), 거래 이름, 응답 시간(마이크로초)을 스레드별 파일에 남긴다.
@RunWith(GrinderRunner)
class TestRunner {

    public static String BASE = "http://app.perf.test:8080"
    public static GTest balanceTest
    public static GTest transferTest
    public static HTTPRequest request
    public static int accounts          // 호출할 계좌 수
    public static int balancePercent    // 잔액 조회 비율(%), 나머지는 이체
    public static long thinkMillis      // 거래 사이에 쉬는 시간(ms)
    BufferedWriter out

    @BeforeProcess
    public static void beforeProcess() {
        HTTPRequestControl.setConnectionTimeout(5000)
        HTTPRequestControl.setSocketTimeout(10000)
        balanceTest = new GTest(1, "잔액 조회")
        transferTest = new GTest(2, "이체")
        request = new HTTPRequest()
        String[] param = (System.getProperty("param") ?: "100000,70,0").split(",")
        accounts = param[0].trim().toInteger()
        balancePercent = param.length > 1 ? param[1].trim().toInteger() : 70
        thinkMillis = param.length > 2 ? param[2].trim().toLong() : 0
        grinder.logger.info("accounts = {}, balancePercent = {}, thinkMillis = {}", accounts, balancePercent, thinkMillis)
    }

    @BeforeThread
    public void beforeThread() {
        balanceTest.record(this, "balance")
        transferTest.record(this, "transfer")
        grinder.statistics.delayReports = true
        new File("/tmp/rt").mkdirs()
        out = new File("/tmp/rt/${grinder.processNumber}-${grinder.threadNumber}.csv").newWriter()
    }

    @AfterThread
    public void afterThread() {
        out.close()
    }

    void saveTime(String name, long start) {
        out.write(System.currentTimeMillis() + "," + name + "," + (System.nanoTime() - start).intdiv(1000) + "\n")
        out.flush()   // 테스트가 끝날 때 버퍼에 남은 기록을 잃지 않게 바로 쓴다
    }

    static String randomAccount() {
        return String.format("A%09d", ThreadLocalRandom.current().nextInt(1, accounts + 1))
    }

    @Test
    public void mix() {
        if (ThreadLocalRandom.current().nextInt(100) < balancePercent) {
            balance()
        } else {
            transfer()
        }
        if (thinkMillis > 0) {
            Thread.sleep(thinkMillis)   // 생각 시간. 기록하는 거래 밖이므로 응답 시간에 들어가지 않는다
        }
    }

    public void balance() {
        long start = System.nanoTime()
        HTTPResponse response = request.GET(BASE + "/accounts/" + randomAccount())
        saveTime("balance", start)
        assertThat(response.statusCode, is(200))
    }

    public void transfer() {
        String from = randomAccount()
        String to = randomAccount()
        while (to == from) {
            to = randomAccount()   // 같은 계좌끼리 이체하지 않게 다시 고른다
        }
        String body = String.format('{"from":"%s","to":"%s","amount":1000}', from, to)
        long start = System.nanoTime()
        HTTPResponse response = request.POST(BASE + "/transfers", body.getBytes("UTF-8"),
                ["Content-Type": "application/json"])
        saveTime("transfer", start)
        assertThat(response.statusCode, is(200))
    }
}
