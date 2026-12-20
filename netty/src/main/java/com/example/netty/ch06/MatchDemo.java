package com.example.netty.ch06;

import io.netty.bootstrap.Bootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.util.concurrent.Future;

// 연결 하나로 요청을 잇달아 보내고 거래 고유번호로 응답을 짝짓는다. 먼저 MockServer 를 띄운다.
public class MatchDemo {

    public static void main(String[] args) throws Exception {
        NioEventLoopGroup group = new NioEventLoopGroup(1);
        PendingHandler handler = new PendingHandler();
        Channel channel = new Bootstrap()
                .group(group)
                .channel(NioSocketChannel.class)
                .handler(new ChannelInitializer<SocketChannel>() {
                    @Override
                    protected void initChannel(SocketChannel ch) {
                        Frames.add(ch.pipeline());
                        ch.pipeline().addLast(handler);
                    }
                })
                .connect("localhost", 9060).sync().channel();

        long start = System.nanoTime();
        int[] delays = {1500, 800, 100};              // 1번은 응답 타임아웃 1초보다 늦다.
        Future<?>[] futures = new Future<?>[delays.length];
        for (int i = 0; i < delays.length; i++) {
            int no = i + 1;
            futures[i] = handler.send(Frames.request(no, delays[i]), 1000)
                    .addListener(f -> System.out.printf("%4dms 요청 %d -> %s%n",
                            (System.nanoTime() - start) / 1000000, no,
                            f.isSuccess() ? f.getNow() : f.cause()));
        }
        for (Future<?> f : futures) {
            f.await();                                // main 스레드에서만 기다린다.
        }
        Thread.sleep(800);                            // 늦게 온 응답을 확인한다.
        System.out.println("기다리는 요청 수 " + handler.pendingCount());
        channel.close().sync();
        group.shutdownGracefully();
    }
}
