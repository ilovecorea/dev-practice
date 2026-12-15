package com.example.deposit.common;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Set;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** 공통 모듈의 구현을 등록한다. 업무 코드는 인터페이스만 주입받는다. */
@Configuration
public class CommonConfig {

    @Bean
    public BusinessDayCalendar businessDayCalendar() {
        // 실습용 휴일 목록. 운영에서는 영업일 테이블에서 읽는다.
        return new InMemoryBusinessDayCalendar(Clock.systemDefaultZone(),
                Set.of(LocalDate.of(2026, 12, 25), LocalDate.of(2027, 1, 1)));
    }

    @Bean
    public TransactionNoGenerator transactionNoGenerator(BusinessDayCalendar calendar) {
        return new InMemoryTransactionNoGenerator(calendar);
    }

    @Bean
    public InMemoryTransactionLogWriter transactionLogWriter() {
        return new InMemoryTransactionLogWriter();
    }
}
