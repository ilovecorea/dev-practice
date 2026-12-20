package com.example.netty.ch08;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.codec.LineBasedFrameDecoder;
import io.netty.handler.codec.string.StringDecoder;
import io.netty.handler.codec.string.StringEncoder;
import io.netty.handler.timeout.IdleStateEvent;
import io.netty.handler.timeout.IdleStateHandler;
import io.netty.util.CharsetUtil;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// LineServer <포트> <이벤트 루프 수> <유휴 제한(초), 0이면 끔>
public class LineServer {
    private static final Logger log = LoggerFactory.getLogger(LineServer.class);

    public static void main(String[] args) throws Exception {
        int port = Integer.parseInt(args[0]);
        int idleSeconds = Integer.parseInt(args[2]);
        EventLoopGroup boss = new NioEventLoopGroup(1);
        EventLoopGroup worker = new NioEventLoopGroup(Integer.parseInt(args[1]));

        new ServerBootstrap().group(boss, worker).channel(NioServerSocketChannel.class)
            .option(ChannelOption.SO_BACKLOG, 1024)          // 서버 소켓에는 option
            .childOption(ChannelOption.SO_KEEPALIVE, true)   // 연결된 소켓에는 childOption
            .childOption(ChannelOption.TCP_NODELAY, true)
            .childHandler(new ChannelInitializer<SocketChannel>() {
                @Override
                protected void initChannel(SocketChannel ch) {
                    ChannelPipeline p = ch.pipeline();
                    if (idleSeconds > 0) {
                        // 읽기가 idleSeconds초 동안 없으면 IdleStateEvent를 보낸다
                        p.addLast(new IdleStateHandler(idleSeconds, 0, 0, TimeUnit.SECONDS));
                    }
                    p.addLast(new LineBasedFrameDecoder(1024));
                    p.addLast(new StringDecoder(CharsetUtil.UTF_8));
                    p.addLast(new StringEncoder(CharsetUtil.UTF_8));
                    p.addLast(new LineHandler());
                }
            }).bind(port).sync();
        log.info("서버 시작: {}", port);

        // 연결 수를 2초마다 남긴다.
        boss.next().scheduleAtFixedRate(
            () -> log.info("연결 수: {}", LineHandler.CONNECTIONS.get()), 2, 2, TimeUnit.SECONDS);
    }

    static class LineHandler extends SimpleChannelInboundHandler<String> {
        static final AtomicInteger CONNECTIONS = new AtomicInteger();

        @Override
        public void channelActive(ChannelHandlerContext ctx) {
            CONNECTIONS.incrementAndGet();
        }

        @Override
        public void channelInactive(ChannelHandlerContext ctx) {
            CONNECTIONS.decrementAndGet();
        }

        @Override
        protected void channelRead0(ChannelHandlerContext ctx, String line) throws Exception {
            if ("slow".equals(line)) {
                callSlowDatabase();     // 문제: 이벤트 루프 스레드가 5초 동안 멈춘다
            }
            ctx.writeAndFlush("OK " + line + "\n");
        }

        private void callSlowDatabase() throws InterruptedException {
            Thread.sleep(5000);         // 응답이 늦은 DB 호출을 흉내 낸다
        }

        @Override
        public void userEventTriggered(ChannelHandlerContext ctx, Object evt) {
            if (evt instanceof IdleStateEvent) {
                log.info("[{}] 유휴 연결 종료: {}", ctx.channel().id(),
                    ((IdleStateEvent) evt).state());
                ctx.close();
            } else {
                ctx.fireUserEventTriggered(evt);
            }
        }
    }
}
