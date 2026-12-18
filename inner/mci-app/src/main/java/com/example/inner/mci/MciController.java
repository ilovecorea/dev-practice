package com.example.inner.mci;

import java.net.SocketTimeoutException;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClient;

/**
 * POST /mci 로 받은 거래를 공통 헤더만 보고 업무 시스템으로 보낸다.
 * 본문(body)은 읽지 않고 그대로 넘긴다. 업무 규칙 확인은 업무 시스템이 한다.
 */
@RestController
public class MciController {

    private static final Logger log = LoggerFactory.getLogger(MciController.class);
    private static final Pattern TX_CODE = Pattern.compile("[A-Z]{3}[0-9]{2}");

    private final MciProperties props;
    private final RestClient client;

    public MciController(MciProperties props) {
        this.props = props;
        SimpleClientHttpRequestFactory f = new SimpleClientHttpRequestFactory();
        f.setConnectTimeout(Duration.ofSeconds(1));
        f.setReadTimeout(Duration.ofSeconds(3));
        this.client = RestClient.builder().requestFactory(f).build();
    }

    @PostMapping("/mci")
    @SuppressWarnings("unchecked")
    public Map<String, Object> receive(@RequestBody Map<String, Object> request) {
        long start = System.nanoTime();
        Map<String, Object> header = request.get("header") instanceof Map<?, ?> m ? (Map<String, Object>) m : Map.of();
        String txCode = str(header.get("txCode"));
        String channel = str(header.get("channel"));
        String guid = str(header.get("guid"));
        String target = "-";
        Map<String, Object> res;
        if (!TX_CODE.matcher(txCode).matches() || !props.channels().contains(channel) || guid.isBlank()) {
            res = error(header, "M001", "공통 헤더가 틀립니다 (txCode=" + txCode + ", channel=" + channel + ", guid=" + guid + ")");
        } else if (!props.routes().containsKey(txCode.substring(0, 3))) {
            res = error(header, "M002", "등록되지 않은 거래 코드입니다 (" + txCode + ")");
        } else {
            target = props.routes().get(txCode.substring(0, 3));
            String url = props.systems().get(target);
            try {
                res = client.post().uri(url).body(request).retrieve().body(Map.class);
            } catch (HttpStatusCodeException e) {
                // 업무 시스템에 연결해 요청을 보냈지만 업무 응답 대신 HTTP 오류를 받았다.
                res = error(header, "M005", target + " 시스템이 오류로 응답했습니다 (HTTP " + e.getStatusCode().value() + ")");
            } catch (RestClientException e) {
                // 연결하지 못했으면 업무 시스템은 거래를 받지 못한 것이다. 응답을 기다리다 시간이 지났으면 처리됐는지 알 수 없다.
                Throwable cause = e.getMostSpecificCause();
                res = cause instanceof SocketTimeoutException
                        ? error(header, "M004", target + " 시스템의 응답 시간이 지났습니다. 처리 결과를 조회해야 합니다 (" + cause.getMessage() + ")")
                        : error(header, "M003", target + " 시스템에 연결하지 못했습니다 (" + cause.getClass().getSimpleName() + ")");
            }
        }
        log.info("MCI guid={} ch={} tx={} -> {} result={} {}ms", guid, channel, txCode, target,
                res.get("resultCode"), (System.nanoTime() - start) / 1_000_000);
        return res;
    }

    private static String str(Object o) {
        return o == null ? "" : o.toString();
    }

    private static Map<String, Object> error(Map<String, Object> header, String code, String message) {
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("header", header);
        res.put("resultCode", code);
        res.put("message", message);
        res.put("body", Map.of());
        return res;
    }
}
