package com.example.netty.ch01;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// Netty 에코 서버. Ctrl+C 로 끝낸다.
public class EchoServer {

    private static final Logger log = LoggerFactory.getLogger(EchoServer.class);

    public static void main(String[] args) throws Exception {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 9001;
        EventLoopGroup boss = new NioEventLoopGroup(1);   // 연결을 받는 스레드
        EventLoopGroup worker = new NioEventLoopGroup();  // 읽고 쓰는 스레드. 기본값은 코어 수 x 2
        try {
            ServerBootstrap bootstrap = new ServerBootstrap()
                    .group(boss, worker)
                    .channel(NioServerSocketChannel.class)
                    // 연결이 들어올 때마다 실행되어 그 연결의 파이프라인을 만든다.
                    .childHandler(new ChannelInitializer<SocketChannel>() {
                        @Override
                        protected void initChannel(SocketChannel ch) {
                            ch.pipeline().addLast("echo", new EchoHandler());
                            log.info("파이프라인 {}", ch.pipeline().names());
                        }
                    });
            ChannelFuture bound = bootstrap.bind(port).sync();   // 포트가 열릴 때까지 기다린다.
            log.info("에코 서버 시작 {}", bound.channel().localAddress());
            bound.channel().closeFuture().sync();                // 서버 채널이 닫힐 때까지 기다린다.
        } finally {
            worker.shutdownGracefully();
            boss.shutdownGracefully();
        }
    }
}
