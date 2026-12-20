package com.example.netty.ch08;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.Channel;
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
import io.netty.util.CharsetUtil;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// GracefulServer <포트> <loop-only | ordered>: 요청마다 업무 스레드에서 5초 동안 처리한다.
public class GracefulServer {
    private static final Logger log = LoggerFactory.getLogger(GracefulServer.class);

    private final EventLoopGroup boss = new NioEventLoopGroup(1);
    private final EventLoopGroup worker = new NioEventLoopGroup();
    private final ExecutorService business = Executors.newFixedThreadPool(4);
    private final long workMillis;
    private Channel serverChannel;

    GracefulServer(long workMillis) {
        this.workMillis = workMillis;
    }

    Channel start(int port) throws InterruptedException {
        serverChannel = new ServerBootstrap().group(boss, worker)
            .channel(NioServerSocketChannel.class)
            .childHandler(new ChannelInitializer<SocketChannel>() {
                @Override
                protected void initChannel(SocketChannel ch) {
                    ch.pipeline().addLast(new LineBasedFrameDecoder(1024),
                        new StringDecoder(CharsetUtil.UTF_8), new StringEncoder(CharsetUtil.UTF_8),
                        new WorkHandler());
                }
            }).bind(port).sync().channel();
        return serverChannel;
    }

    // 문제: 업무 스레드가 처리 중인 요청을 기다리지 않고 이벤트 루프부터 끝낸다.
    void stopLoopOnly() throws InterruptedException {
        boss.shutdownGracefully();
        worker.shutdownGracefully().sync();
        log.info("이벤트 루프 종료");
    }

    // 해결: 새 연결을 막고, 처리 중인 업무를 기다린 뒤, 응답을 내보낼 이벤트 루프를 끝낸다.
    void stopOrdered(long waitSeconds) throws InterruptedException {
        serverChannel.close().sync();
        log.info("1) 포트를 닫아 새 연결을 받지 않는다");

        business.shutdown();
        boolean done = business.awaitTermination(waitSeconds, TimeUnit.SECONDS);
        log.info("2) 업무 처리 {}", done ? "완료" : "시간 초과, 남은 요청은 응답하지 못한다");

        boss.shutdownGracefully(0, 5, TimeUnit.SECONDS);
        worker.shutdownGracefully(1, 5, TimeUnit.SECONDS).sync();
        log.info("3) 이벤트 루프 종료");
    }

    private class WorkHandler extends SimpleChannelInboundHandler<String> {
        @Override
        protected void channelRead0(ChannelHandlerContext ctx, String line) {
            log.info("요청 받음: {}", line);
            business.execute(() -> {
                try {
                    Thread.sleep(workMillis);   // 오래 걸리는 업무를 흉내 낸다
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
                ctx.writeAndFlush("OK " + line + "\n").addListener(f ->
                    log.info("응답 전송 {}: {}", f.isSuccess() ? "성공" : "실패", line));
            });
        }
    }

    public static void main(String[] args) throws Exception {
        GracefulServer server = new GracefulServer(5000);
        server.start(Integer.parseInt(args[0]));
        log.info("서버 시작: {} {}", args[0], args[1]);

        // kill <PID>(SIGTERM)를 받으면 JVM이 종료 훅을 실행하고, 훅이 끝나면 프로세스가 끝난다.
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            log.info("종료 신호 받음");
            try {
                if ("ordered".equals(args[1])) {
                    server.stopOrdered(20);
                } else {
                    server.stopLoopOnly();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "shutdown"));
    }
}
