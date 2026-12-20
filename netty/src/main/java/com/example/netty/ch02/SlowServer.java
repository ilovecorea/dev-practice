package com.example.netty.ch02;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.codec.LineBasedFrameDecoder;
import io.netty.handler.codec.string.StringDecoder;
import io.netty.handler.codec.string.StringEncoder;
import io.netty.util.concurrent.DefaultEventExecutorGroup;
import io.netty.util.concurrent.DefaultThreadFactory;
import io.netty.util.concurrent.EventExecutorGroup;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// SLOW 를 받으면 3초 뒤에, 그 밖의 요청에는 바로 응답한다. 인자로 방식을 고른다.
//   block    이벤트 루프에서 Thread.sleep
//   executor 별도 스레드 그룹에서 Thread.sleep
//   schedule 이벤트 루프에 3초 뒤 실행할 작업을 예약
public class SlowServer {

    private static final Logger log = LoggerFactory.getLogger(SlowServer.class);

    public static void main(String[] args) throws Exception {
        String mode = args.length > 0 ? args[0] : "block";
        EventLoopGroup boss = new NioEventLoopGroup(1, new DefaultThreadFactory("boss"));
        EventLoopGroup worker = new NioEventLoopGroup(2, new DefaultThreadFactory("worker"));
        // 오래 걸리는 작업을 맡을 스레드 4개
        EventExecutorGroup business =
                new DefaultEventExecutorGroup(4, new DefaultThreadFactory("business"));
        try {
            new ServerBootstrap().group(boss, worker)
                    .channel(NioServerSocketChannel.class)
                    .childHandler(new ChannelInitializer<SocketChannel>() {
                        @Override
                        protected void initChannel(SocketChannel ch) {
                            ch.pipeline().addLast(new LineBasedFrameDecoder(1024));   // 줄 단위로 나눈다.
                            ch.pipeline().addLast(new StringDecoder(), new StringEncoder());
                            if (mode.equals("block")) {
                                ch.pipeline().addLast(new SleepHandler());
                            } else if (mode.equals("executor")) {
                                // 첫 인자로 넘긴 그룹의 스레드가 이 핸들러를 실행한다.
                                ch.pipeline().addLast(business, new SleepHandler());
                            } else {
                                ch.pipeline().addLast(new ScheduleHandler());
                            }
                        }
                    })
                    .bind(9020).sync();
            log.info("서버 시작, 방식 {}", mode);
            Thread.currentThread().join();   // Ctrl+C 를 누를 때까지 기다린다.
        } finally {
            worker.shutdownGracefully();
            boss.shutdownGracefully();
            business.shutdownGracefully();
        }
    }

    static class SleepHandler extends SimpleChannelInboundHandler<String> {
        @Override
        protected void channelRead0(ChannelHandlerContext ctx, String msg) throws Exception {
            log.info("{} 처리 시작", msg);
            if (msg.startsWith("SLOW")) {
                Thread.sleep(3000);   // 느린 DB 조회나 외부 호출을 흉내 낸다.
            }
            ctx.writeAndFlush(msg + " OK\n");
        }
    }

    static class ScheduleHandler extends SimpleChannelInboundHandler<String> {
        @Override
        protected void channelRead0(ChannelHandlerContext ctx, String msg) {
            log.info("{} 처리 시작", msg);
            if (msg.startsWith("SLOW")) {
                // 3초 뒤에 할 일만 등록하고 바로 돌아간다.
                ctx.channel().eventLoop().schedule(() -> {
                    log.info("{} 예약한 작업 실행", msg);
                    ctx.writeAndFlush(msg + " OK\n");
                }, 3, TimeUnit.SECONDS);
                return;
            }
            ctx.writeAndFlush(msg + " OK\n");
        }
    }
}
