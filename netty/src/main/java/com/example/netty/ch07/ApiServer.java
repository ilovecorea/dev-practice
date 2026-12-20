package com.example.netty.ch07;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.codec.http.HttpObjectAggregator;
import io.netty.handler.codec.http.HttpServerCodec;
import io.netty.handler.ssl.SslContext;
import io.netty.handler.ssl.SslContextBuilder;
import java.io.File;
import java.net.InetSocketAddress;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// 평문: ApiServer 9070
// TLS : ApiServer 9071 work/ch07/server.crt work/ch07/server.key
public class ApiServer {
    private static final Logger log = LoggerFactory.getLogger(ApiServer.class);
    static final int MAX_BODY = 1024;   // 실습에서 413을 쉽게 보려고 작게 잡은 본문 최대 크기

    // sslContext가 null이면 평문으로 받는다.
    static Channel start(EventLoopGroup boss, EventLoopGroup worker, int port,
                         SslContext sslContext) throws InterruptedException {
        ServerBootstrap b = new ServerBootstrap()
            .group(boss, worker)
            .channel(NioServerSocketChannel.class)
            .childHandler(new ChannelInitializer<SocketChannel>() {
                @Override
                protected void initChannel(SocketChannel ch) {
                    ChannelPipeline p = ch.pipeline();
                    if (sslContext != null) {
                        p.addLast(sslContext.newHandler(ch.alloc())); // 반드시 맨 앞에 둔다
                    }
                    p.addLast(new HttpServerCodec());               // 바이트와 HTTP 객체 변환
                    p.addLast(new HttpObjectAggregator(MAX_BODY));  // 나뉜 본문을 합친다
                    p.addLast(new ApiHandler());
                }
            });
        return b.bind(port).sync().channel();
    }

    public static void main(String[] args) throws Exception {
        int port = Integer.parseInt(args[0]);
        SslContext ssl = null;
        if (args.length == 3) {
            ssl = SslContextBuilder.forServer(new File(args[1]), new File(args[2])).build();
        }
        EventLoopGroup boss = new NioEventLoopGroup(1);
        EventLoopGroup worker = new NioEventLoopGroup();
        try {
            Channel ch = start(boss, worker, port, ssl);
            log.info("{} 서버 시작: {}", ssl == null ? "HTTP" : "HTTPS",
                ((InetSocketAddress) ch.localAddress()).getPort());
            ch.closeFuture().sync();    // Ctrl+C로 끝낸다
        } finally {
            boss.shutdownGracefully();
            worker.shutdownGracefully();
        }
    }
}
