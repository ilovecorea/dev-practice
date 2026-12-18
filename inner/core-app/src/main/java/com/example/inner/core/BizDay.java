package com.example.inner.core;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

/** 영업일. 날짜가 바뀌어도 마감 전까지는 같은 영업일로 거래를 기록한다. */
@Component
public class BizDay {
    private final JdbcClient db;

    public BizDay(JdbcClient db) {
        this.db = db;
    }

    public String today() {
        return db.sql("SELECT biz_dt FROM biz_day WHERE id = 1").query(String.class).single();
    }
}
