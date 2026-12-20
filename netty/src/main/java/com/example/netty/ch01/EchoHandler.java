package com.example.netty.ch01;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import java.nio.charset.StandardCharsets;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// 받은 데이터를 그대로 돌려준다. 메서드가 호출되는 순서를 로그로 남긴다.
public class EchoHandler extends ChannelInboundHandlerAdapter {

    private static final Logger log = LoggerFactory.getLogger(EchoHandler.class);

    @Override
    public void handlerAdded(ChannelHandlerContext ctx) {
        log.info("1. handlerAdded        {}", ctx.channel().id());
    }

    @Override
    public void channelRegistered(ChannelHandlerContext ctx) {
        log.info("2. channelRegistered   이벤트 루프에 등록");
        ctx.fireChannelRegistered();   // 다음 핸들러로 이벤트를 넘긴다.
    }

    @Override
    public void channelActive(ChannelHandlerContext ctx) {
        log.info("3. channelActive       {}", ctx.channel().remoteAddress());
        ctx.fireChannelActive();
    }

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) {
        ByteBuf buf = (ByteBuf) msg;   // 디코더가 없으면 ByteBuf 가 그대로 들어온다.
        log.info("4. channelRead         {}바이트 [{}]", buf.readableBytes(),
                buf.toString(StandardCharsets.UTF_8).trim());
        ctx.write(buf);                // 보낼 데이터로 쌓아 둔다. 아직 보내지 않는다.
    }

    @Override
    public void channelReadComplete(ChannelHandlerContext ctx) {
        log.info("5. channelReadComplete flush 로 전송");
        ctx.flush();                   // 쌓아 둔 데이터를 소켓으로 보낸다.
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) {
        log.info("6. channelInactive     연결 종료");
        ctx.fireChannelInactive();
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
        log.error("예외가 발생해 연결을 닫는다", cause);
        ctx.close();
    }
}
