package com.example.fw;

import java.util.Map;
import java.util.Properties;

import jakarta.annotation.Resource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

/** tx-mapping.properties 에서 거래 코드에 맞는 빈 이름을 찾아 실행한다. */
@Component("txDispatcher")
public class TxDispatcher {

    @Resource(name = "txMapping")
    private Properties txMapping;

    @Autowired
    private ApplicationContext context;

    public Map<String, Object> dispatch(String txCode, Map<String, String> in) {
        String beanName = txMapping.getProperty(txCode);
        if (beanName == null) {
            throw new BizException("E9001", "등록되지 않은 거래 코드: " + txCode);
        }
        TxService service = (TxService) context.getBean(beanName);
        return service.execute(in);
    }
}
