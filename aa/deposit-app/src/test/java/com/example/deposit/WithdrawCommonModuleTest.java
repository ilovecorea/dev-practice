package com.example.deposit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.deposit.common.BizException;
import com.example.deposit.common.InMemoryTransactionLogWriter;
import com.example.deposit.common.TransactionLog;
import com.example.deposit.transaction.WithdrawService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

/** 출금 거래가 공통 모듈을 설계서의 사용 가이드대로 쓰는지 확인한다. */
@SpringBootTest
@ExtendWith(OutputCaptureExtension.class)
class WithdrawCommonModuleTest {

    @Autowired
    WithdrawService withdrawService;

    @Autowired
    InMemoryTransactionLogWriter transactionLogWriter;

    @Test
    void writesTransactionLogForSuccessAndFailure(CapturedOutput output) {
        withdrawService.withdraw("1101234567890", 10_000);
        assertThatThrownBy(() -> withdrawService.withdraw("1101234567890", 1_000_000))
                .isInstanceOf(BizException.class);

        List<TransactionLog> logs = transactionLogWriter.findAll();
        logs.forEach(System.out::println);
        assertThat(logs).extracting(TransactionLog::resultCode).containsExactly("0000", "DEP-E002");
        assertThat(logs).allSatisfy(l -> assertThat(l.transactionNo()).matches("[0-9]{15}"));
        // 15자리 거래번호는 로그 마스킹 정규식(13자리)에 걸리지 않고 그대로 남는다.
        assertThat(output).contains("거래번호=" + logs.get(0).transactionNo());
    }
}
