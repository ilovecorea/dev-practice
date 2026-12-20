package com.example.camel.ch05;

import org.apache.camel.component.netty.TimeoutCorrelationManagerSupport;

/** 전문 맨 앞의 거래번호로 요청과 응답의 짝을 맞춘다. */
class TranNoCorrelation extends TimeoutCorrelationManagerSupport {

    @Override
    public String getRequestCorrelationId(Object request) {
        return request.toString().split("\\|")[0];
    }

    @Override
    public String getResponseCorrelationId(Object response) {
        return response.toString().split("\\|")[0];
    }
}
