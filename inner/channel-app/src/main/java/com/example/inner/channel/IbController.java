package com.example.inner.channel;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

/**
 * 인터넷뱅킹 화면이 부르는 API.
 * 입력 형식(자릿수, 숫자 여부, 길이)은 여기서 확인해 잘못된 요청을 계정계로 보내지 않는다.
 * 잔액, 계좌 상태, 한도 같은 업무 규칙은 확인하지 않는다. 그 확인은 계정계가 한다.
 */
@RestController
public class IbController {

    private static final Pattern ACCT = Pattern.compile("[0-9]{14}");

    private final MciClient mci;

    public IbController(MciClient mci) {
        this.mci = mci;
    }

    /** 계좌 화면: 잔액 조회(BAL01)와 최근 거래 조회(HIS01) 두 거래의 결과를 한 화면 값으로 조립한다. */
    @GetMapping("/ib/accounts/{acctNo}")
    @SuppressWarnings("unchecked")
    public ResponseEntity<Map<String, Object>> account(@PathVariable String acctNo, @RequestHeader("X-User-Id") String userId) {
        if (!ACCT.matcher(acctNo).matches()) {
            return badRequest("계좌 번호는 숫자 14자리입니다");
        }
        Map<String, Object> bal = mci.send("BAL01", userId, Map.of("acctNo", acctNo));
        if (!"0000".equals(bal.get("resultCode"))) {
            return ResponseEntity.ok(bal);
        }
        Map<String, Object> his = mci.send("HIS01", userId, Map.of("acctNo", acctNo, "count", 3));
        Map<String, Object> b = (Map<String, Object>) bal.get("body");
        Map<String, Object> screen = new LinkedHashMap<>();
        screen.put("acctNo", acctNo.substring(0, 3) + "-" + acctNo.substring(3, 9) + "-" + acctNo.substring(9));
        screen.put("owner", b.get("custName"));
        screen.put("balance", String.format("%,d원", ((Number) b.get("balance")).longValue()));
        screen.put("recent", ((List<Map<String, Object>>) ((Map<String, Object>) his.get("body")).get("items")).stream()
                .map(i -> i.get("bizDt") + " " + label(i.get("txType")) + " " + String.format("%,d원", ((Number) i.get("amount")).longValue()))
                .toList());
        return ResponseEntity.ok(Map.of("resultCode", "0000", "screen", screen));
    }

    /** 이체 화면의 [이체] 버튼. */
    @PostMapping("/ib/transfer")
    public ResponseEntity<Map<String, Object>> transfer(@RequestBody Map<String, String> form, @RequestHeader("X-User-Id") String userId) {
        String from = form.getOrDefault("fromAcct", "");
        String to = form.getOrDefault("toAcct", "");
        String amount = form.getOrDefault("amount", "");
        String memo = form.getOrDefault("memo", "");
        if (!ACCT.matcher(from).matches() || !ACCT.matcher(to).matches()) {
            return badRequest("계좌 번호는 숫자 14자리입니다");
        }
        if (!amount.matches("[1-9][0-9]{0,11}")) {
            return badRequest("이체 금액은 1원 이상의 숫자입니다");
        }
        if (memo.length() > 10) {
            return badRequest("받는 분 통장 표시는 10자까지입니다");
        }
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("fromAcct", from);
        body.put("toAcct", to);
        body.put("amount", Long.parseLong(amount));
        body.put("memo", memo);
        return ResponseEntity.ok(mci.send("TRF01", userId, body));
    }

    private static String label(Object txType) {
        return switch (String.valueOf(txType)) {
            case "DEP" -> "입금";
            case "WDR" -> "출금";
            case "TRF_OUT" -> "이체출금";
            case "TRF_IN" -> "이체입금";
            default -> String.valueOf(txType);
        };
    }

    private static ResponseEntity<Map<String, Object>> badRequest(String message) {
        return ResponseEntity.badRequest().body(Map.of("resultCode", "C001", "message", message));
    }
}
