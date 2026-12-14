package com.example.trouble;

import java.util.Map;
import java.util.regex.Pattern;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class BulkTransferController {

    // 대량이체 파일의 한 줄은 쉼표로 구분한 필드 12개이고, 마지막 필드는 숫자다.
    // (.*,) 의 .* 가 쉼표도 받아들이므로, 맞지 않는 줄이면 쉼표를 나누는 방법을 모두 시도한다.
    private static final Pattern LINE = Pattern.compile("^(.*,){11}\\d+$");

    // 고친 규칙. 필드 안에는 쉼표가 없으므로, 줄을 나누는 방법이 하나뿐이다.
    private static final Pattern LINE_FIXED = Pattern.compile("^([^,]*,){11}\\d+$");

    @PostMapping("/api/bulk-transfers/validate")
    public Map<String, Object> validate(@RequestBody String file) {
        return check(file, LINE);
    }

    @PostMapping("/api/bulk-transfers/validate-fixed")
    public Map<String, Object> validateFixed(@RequestBody String file) {
        return check(file, LINE_FIXED);
    }

    private Map<String, Object> check(String file, Pattern pattern) {
        long start = System.nanoTime();
        int lines = 0;
        int invalid = 0;
        for (String line : file.split("\n")) {
            lines++;
            if (!pattern.matcher(line).matches()) {
                invalid++;
            }
        }
        return Map.of("lines", lines, "invalid", invalid, "ms", (System.nanoTime() - start) / 1_000_000);
    }
}
