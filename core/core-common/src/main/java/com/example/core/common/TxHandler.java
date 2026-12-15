package com.example.core.common;

import java.util.Map;
import java.util.Set;

/** 업무 모듈이 거래 코드 하나마다 구현하는 거래 처리기. */
public interface TxHandler {

    /** 이 처리기가 맡는 거래 코드. */
    String txCode();

    /** 이 거래를 요청할 수 있는 채널. */
    default Set<String> channels() {
        return Set.of("BRANCH", "INTERNET", "ATM");
    }

    /** 같은 거래 고유번호로 두 번 처리하면 안 되는 거래인가. 잔액을 바꾸는 거래는 true. */
    default boolean preventDuplicate() {
        return true;
    }

    Object handle(TxContext tx, Map<String, Object> body);
}
