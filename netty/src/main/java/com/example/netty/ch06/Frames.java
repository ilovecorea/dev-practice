package com.example.netty.ch06;

import io.netty.channel.ChannelPipeline;
import io.netty.handler.codec.LengthFieldBasedFrameDecoder;
import io.netty.handler.codec.LengthFieldPrepender;
import io.netty.handler.codec.string.StringDecoder;
import io.netty.handler.codec.string.StringEncoder;
import java.nio.charset.StandardCharsets;

// 서버와 클라이언트가 함께 쓰는 코덱. 길이(2바이트) + 본문 문자열
public class Frames {

    static void add(ChannelPipeline p) {
        p.addLast(new LengthFieldBasedFrameDecoder(1024, 0, 2, 0, 2));
        p.addLast(new LengthFieldPrepender(2));
        p.addLast(new StringDecoder(StandardCharsets.UTF_8));
        p.addLast(new StringEncoder(StandardCharsets.UTF_8));
    }

    // 거래 고유번호 10자리 + 서버가 기다릴 시간 4자리
    static String request(int no, int delayMillis) {
        return String.format("%010d%04d", no, delayMillis);
    }
}
