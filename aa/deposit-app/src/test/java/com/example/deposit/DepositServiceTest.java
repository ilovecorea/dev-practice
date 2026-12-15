package com.example.deposit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.deposit.common.BizException;
import com.example.deposit.common.InMemoryTransactionLogWriter;
import com.example.deposit.common.TransactionLog;
import com.example.deposit.transaction.DepositService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;

/**
 * 리뷰 지적(R-002, R-004, R-005)을 조치한 입금 거래를 확인한다.
 * 거래 로그를 메모리에 쌓으므로, 다른 테스트가 이 테스트의 거래 로그를 보지 않게 끝난 뒤 컨텍스트를 버린다.
 */
@SpringBootTest
@DirtiesContext
class DepositServiceTest {

    @Autowired
    DepositService depositService;

    @Autowired
    InMemoryTransactionLogWriter transactionLogWriter;

    @Test
    void writesTransactionLogForSuccessAndBizError() {
        depositService.deposit("1101234567890", 50_000);
        assertThatThrownBy(() -> depositService.deposit("1101234567890", 0))
                .isInstanceOf(BizException.class);
        assertThatThrownBy(() -> depositService.deposit("1101234567890", 20_000_000))
                .isInstanceOf(BizException.class);

        assertThat(transactionLogWriter.findAll())
                .filteredOn(l -> l.transactionCode().equals("DEP"))
                .extracting(TransactionLog::resultCode)
                .containsExactly("0000", "DEP-E003", "DEP-E004");
    }
}
