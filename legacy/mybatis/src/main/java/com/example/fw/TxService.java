package com.example.fw;

import java.util.Map;

/** 거래 하나를 처리하는 업무 서비스. 거래 코드마다 구현체가 하나씩 있다. */
public interface TxService {
    Map<String, Object> execute(Map<String, String> in);
}
