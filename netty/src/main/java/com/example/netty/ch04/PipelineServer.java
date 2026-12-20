package com.example.netty.ch04;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.codec.LineBasedFrameDecoder;
import io.netty.handler.codec.string.StringDecoder;
import io.netty.handler.codec.string.StringEncoder;
import java.nio.charset.StandardCharsets;

// 잔액 조회 서버. 인자로 no-error 를 주면 예외 처리 핸들러를 뺀다. Ctrl+C 로 끝낸다.
public class PipelineServer {

    static void build(ChannelPipeline p, boolean withErrorHandler) {
        p.addLast("line", new LineBasedFrameDecoder(1024));                // 줄 단위로 자르기
        p.addLast("decoder", new StringDecoder(StandardCharsets.UTF_8));   // 바이트를 문자열로
        p.addLast("encoder", new StringEncoder(StandardCharsets.UTF_8));   // 문자열을 바이트로
        p.addLast("log", new AccessLogHandler());
        p.addLast("balance", new BalanceHandler());
        if (withErrorHandler) {
            p.addLast("error", new ErrorHandler());                        // 항상 맨 뒤
        }
    }

    public static void main(String[] args) throws Exception {
        boolean withErrorHandler = args.length == 0 || !"no-error".equals(args[0]);
        EventLoopGroup boss = new NioEventLoopGroup(1);
        EventLoopGroup worker = new NioEventLoopGroup();
        try {
            Channel server = new ServerBootstrap()
                    .group(boss, worker)
                    .channel(NioServerSocketChannel.class)
                    .childHandler(new ChannelInitializer<SocketChannel>() {
                        @Override
                        protected void initChannel(SocketChannel ch) {
                            build(ch.pipeline(), withErrorHandler);
                        }
                    })
                    .bind(9040).sync().channel();
            System.out.println("잔액 조회 서버 시작 9040, 예외 처리 핸들러: " + withErrorHandler);
            server.closeFuture().sync();
        } finally {
            worker.shutdownGracefully();
            boss.shutdownGracefully();
        }
    }
}
