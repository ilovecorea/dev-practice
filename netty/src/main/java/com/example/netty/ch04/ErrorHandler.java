package com.example.netty.ch04;

import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import java.io.IOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// 예외 처리: 파이프라인의 맨 뒤에 두어 받은 데이터를 처리하다 생긴 예외를 모두 받는다.
public class ErrorHandler extends ChannelInboundHandlerAdapter {

    private static final Logger log = LoggerFactory.getLogger(ErrorHandler.class);

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
        if (cause instanceof IllegalArgumentException) {
            // 요청이 잘못된 경우: 오류를 응답하고 연결은 유지한다.
            log.warn("{} 업무 오류: {}", ctx.channel().id(), cause.getMessage());
            ctx.writeAndFlush("ERR " + cause.getMessage() + "\n");
        } else if (cause instanceof IOException) {
            // 상대가 연결을 끊은 경우: 응답을 보낼 수 없으므로 닫기만 한다.
            log.info("{} 연결 끊김: {}", ctx.channel().id(), cause.getMessage());
            ctx.close();
        } else {
            // 예상하지 못한 예외: 원인을 남기고, 응답을 보낸 뒤 연결을 닫는다.
            log.error("{} 시스템 오류", ctx.channel().id(), cause);
            ctx.writeAndFlush("ERR system\n").addListener(ChannelFutureListener.CLOSE);
        }
    }
}
