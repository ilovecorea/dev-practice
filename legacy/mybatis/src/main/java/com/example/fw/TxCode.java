package com.example.fw;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** 업무 서비스가 처리하는 거래 코드. tx-mapping.properties 를 대신한다. */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface TxCode {
    String value();
}
