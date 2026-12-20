package com.example.netty.ch06;

import io.netty.bootstrap.Bootstrap;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.util.concurrent.Future;

// 실패한 단계마다 다른 예외를 출력한다. 먼저 MockServer 를 띄운다.
public class TimeoutDemo {

    static void call(Bootstrap bootstrap, String host, int port) throws InterruptedException {
        long start = System.nanoTime();
        ChannelFuture connect = bootstrap.connect(host, port).await();
        Throwable cause;
        if (!connect.isSuccess()) {
            cause = connect.cause();                       // 요청을 보내기 전에 실패했다.
        } else {
            PendingHandler handler = connect.channel().pipeline().get(PendingHandler.class);
            Future<String> response = handler.send(Frames.request(1, 3000), 1000).await();
            cause = response.cause();                      // 요청은 보냈다.
            connect.channel().close();
        }
        System.out.printf("%s:%d %dms%n  %s%n", host, port,
                (System.nanoTime() - start) / 1000000, cause);
    }

    public static void main(String[] args) throws Exception {
        NioEventLoopGroup group = new NioEventLoopGroup(1);
        Bootstrap bootstrap = new Bootstrap()
                .group(group)
                .channel(NioSocketChannel.class)
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, 2000)   // 기본값은 30000(30초)
                .handler(new ChannelInitializer<SocketChannel>() {
                    @Override
                    protected void initChannel(SocketChannel ch) {
                        Frames.add(ch.pipeline());
                        ch.pipeline().addLast(new PendingHandler());
                    }
                });
        call(bootstrap, "localhost", 9069);    // 아무도 열지 않은 포트
        call(bootstrap, "192.0.2.1", 9060);    // 응답하지 않는 주소(문서용으로 예약된 대역)
        call(bootstrap, "localhost", 9060);    // 응답을 3초 뒤에 보내는 서버
        group.shutdownGracefully();
    }
}
