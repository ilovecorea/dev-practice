package com.example.core.common;

import java.time.LocalDate;
import java.util.Map;
import java.util.Set;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

/** SY0001 일자 전환: 계정계 영업일을 다음 영업일로 바꾼다. 운영 채널에서만 요청할 수 있다. */
@Component
public class DateSwitchHandler implements TxHandler {

    private final JdbcClient jdbc;
    private final BusinessDay businessDay;

    public DateSwitchHandler(JdbcClient jdbc, BusinessDay businessDay) {
        this.jdbc = jdbc;
        this.businessDay = businessDay;
    }

    @Override
    public String txCode() {
        return "SY0001";
    }

    @Override
    public Set<String> channels() {
        return Set.of("OPER");
    }

    @Override
    public Object handle(TxContext tx, Map<String, Object> body) {
        // 영업일 행을 잠가, 일자 전환 두 건이 동시에 실행되어도, 뒤의 요청은 잠금이 풀린 뒤 fromDate 비교에서 거절된다.
        String before = jdbc.sql("SELECT ctl_value FROM sys_control WHERE ctl_key = 'BIZ_DATE' FOR UPDATE WAIT 3")
                .query(String.class).single();
        // 요청한 운영자가 알고 있는 영업일과 다르면, 다른 요청이 이미 영업일을 넘긴 것이다.
        String fromDate = (String) body.get("fromDate");
        if (!before.equals(fromDate)) {
            throw new BizException(ErrorCode.C007, fromDate, before);
        }
        LocalDate next = businessDay.nextBizDate(LocalDate.parse(before, BusinessDay.YMD));
        String after = next.format(BusinessDay.YMD);
        jdbc.sql("UPDATE sys_control SET ctl_value = ?, updated_at = SYSDATE WHERE ctl_key = 'BIZ_DATE'")
                .param(after).update();
        return Map.of("before", before, "after", after);
    }
}
