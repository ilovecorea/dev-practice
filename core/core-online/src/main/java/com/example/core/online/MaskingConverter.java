package com.example.core.online;

import ch.qos.logback.classic.pattern.MessageConverter;
import ch.qos.logback.classic.spi.ILoggingEvent;
import com.example.core.common.Masker;

/** 로그 메시지 안의 계좌번호를 가린다. logback-spring.xml 의 %maskedMsg 로 쓴다. */
public class MaskingConverter extends MessageConverter {

    @Override
    public String convert(ILoggingEvent event) {
        return Masker.maskText(super.convert(event));
    }
}
