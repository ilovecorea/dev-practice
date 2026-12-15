package com.example.fw;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.aop.support.AopUtils;
import org.springframework.stereotype.Component;

/** 시작할 때 @TxCode 로 거래 코드와 서비스의 대응을 만들고, 거래 코드에 맞는 서비스를 실행한다. */
@Component
public class TxDispatcher {

    private final Map<String, TxService> services = new HashMap<>();

    public TxDispatcher(List<TxService> list) {
        for (TxService service : list) {
            Class<?> type = AopUtils.getTargetClass(service);
            TxCode txCode = type.getAnnotation(TxCode.class);
            if (txCode == null) {
                throw new IllegalStateException("@TxCode 가 없는 서비스: " + type.getName());
            }
            TxService old = services.put(txCode.value(), service);
            if (old != null) {
                throw new IllegalStateException("거래 코드 중복: " + txCode.value());
            }
        }
    }

    public Map<String, Object> dispatch(String txCode, Map<String, String> in) {
        if (txCode == null) {
            // 전환 전과 같이 500으로 응답한다. 전환 전에는 Properties.getProperty(null) 이 NullPointerException 을 던졌다.
            throw new IllegalArgumentException("txCode 가 없습니다");
        }
        TxService service = services.get(txCode);
        if (service == null) {
            throw new BizException("E9001", "등록되지 않은 거래 코드: " + txCode);
        }
        return service.execute(in);
    }
}
