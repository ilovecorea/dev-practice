package com.example.core.account;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

/** 계좌 일련번호를 시퀀스 또는 채번 테이블로 만든다. 방식은 core.numbering 설정으로 고른다. */
@Component
public class SerialNumberer {

    private final JdbcClient jdbc;
    private final String mode;

    public SerialNumberer(JdbcClient jdbc, @Value("${core.numbering:sequence}") String mode) {
        this.jdbc = jdbc;
        this.mode = mode;
    }

    public String mode() {
        return mode;
    }

    public long next(String branch, String product) {
        return mode.equals("table") ? nextFromTable(branch + "-" + product) : nextFromSequence();
    }

    /** 시퀀스: 잠그지 않고 번호를 받는다. 롤백해도 받은 번호는 돌아오지 않는다. */
    private long nextFromSequence() {
        return jdbc.sql("SELECT account_seq.NEXTVAL FROM dual").query(Long.class).single();
    }

    /** 채번 테이블: 마지막 번호 행을 잠그고 1을 더한다. 롤백하면 번호도 함께 돌아온다. */
    private long nextFromTable(String key) {
        long last = jdbc.sql("SELECT last_no FROM numbering WHERE num_name = 'ACCOUNT' AND num_key = ? FOR UPDATE WAIT 3")
                .param(key)
                .query(Long.class)
                .optional()
                .orElseThrow(() -> new IllegalStateException("채번 키가 없습니다: " + key));
        jdbc.sql("UPDATE numbering SET last_no = ? WHERE num_name = 'ACCOUNT' AND num_key = ?")
                .params(last + 1, key)
                .update();
        return last + 1;
    }
}
