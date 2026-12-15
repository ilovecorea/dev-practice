package com.example.deposit;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

/** LOG-04: 코드에서 계좌번호를 가리지 않아도 로그 출력 단계에서 가려지는지 확인한다. */
@SpringBootTest
@ExtendWith(OutputCaptureExtension.class)
class LogMaskingTest {

    private static final Logger log = LoggerFactory.getLogger(LogMaskingTest.class);

    @Test
    void accountNoIsMaskedInLog(CapturedOutput output) {
        String no = "1101234567890";
        log.info("입금 완료 계좌={}", no);

        assertThat(output).contains("입금 완료 계좌=110*******890");
        assertThat(output).doesNotContain("1101234567890");
    }
}
