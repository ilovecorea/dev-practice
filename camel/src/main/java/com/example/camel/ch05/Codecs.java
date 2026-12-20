package com.example.camel.ch05;

import java.nio.charset.Charset;

import io.netty.handler.codec.LengthFieldPrepender;
import org.apache.camel.CamelContext;
import org.apache.camel.component.netty.ChannelHandlerFactories;

/** 전문 앞에 4바이트 이진 정수로 길이를 적는 코덱을 레지스트리에 등록한다. */
final class Codecs {

    static final Charset CHARSET = Charset.forName("EUC-KR");

    /** 엔드포인트 URI에 붙이는 코덱 옵션. 보낼 때는 encoders의 뒤쪽부터 실행된다. */
    static final String OPTIONS = "encoders=#lenEnc,#strEnc&decoders=#lenDec,#strDec";

    private Codecs() {
    }

    static void bind(CamelContext context) {
        // 최대 4096바이트, 길이 필드는 0번째부터 4바이트, 보정 0, 앞 4바이트는 떼어 낸다.
        context.getRegistry().bind("lenDec",
                ChannelHandlerFactories.newLengthFieldBasedFrameDecoder(4096, 0, 4, 0, 4));
        context.getRegistry().bind("strDec",
                ChannelHandlerFactories.newStringDecoder(CHARSET, "tcp"));
        // LengthFieldPrepender는 @Sharable이므로 인스턴스 하나를 함께 써도 된다.
        context.getRegistry().bind("lenEnc", new LengthFieldPrepender(4));
        context.getRegistry().bind("strEnc",
                ChannelHandlerFactories.newStringEncoder(CHARSET, "tcp"));
    }
}
