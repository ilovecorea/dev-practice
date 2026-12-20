package com.example.netty.ch04;

import io.netty.channel.ChannelDuplexHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelPromise;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// 로깅: 요청과 응답, 처리 시간을 남긴다. 연결마다 값을 저장하므로 연결마다 새로 만든다.
public class AccessLogHandler extends ChannelDuplexHandler {

    private static final Logger log = LoggerFactory.getLogger(AccessLogHandler.class);

    private long startNanos;

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) {
        startNanos = System.nanoTime();
        log.info("{} 요청 [{}]", ctx.channel().id(), msg);
        ctx.fireChannelRead(msg);          // 넘기지 않으면 업무 핸들러가 실행되지 않는다.
    }

    @Override
    public void write(ChannelHandlerContext ctx, Object msg, ChannelPromise promise) {
        String reply = String.valueOf(msg).trim();
        promise.addListener(future -> {    // 실제로 보낸 뒤에 실행된다.
            long micros = (System.nanoTime() - startNanos) / 1000;
            String result = future.isSuccess() ? "전송" : "전송 실패 " + future.cause();
            log.info("{} 응답 [{}] {} {}us", ctx.channel().id(), reply, result, micros);
        });
        ctx.write(msg, promise);
    }
}
