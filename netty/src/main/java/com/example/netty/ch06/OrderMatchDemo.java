package com.example.netty.ch06;

import io.netty.bootstrap.Bootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

// 잘못된 방법: 거래 고유번호를 보지 않고 다음에 온 응답을 방금 보낸 요청의 응답으로 쓴다.
public class OrderMatchDemo {

    private static final BlockingQueue<String> RESPONSES = new LinkedBlockingQueue<>();

    static class QueueHandler extends SimpleChannelInboundHandler<String> {
        @Override
        protected void channelRead0(ChannelHandlerContext ctx, String msg) {
            RESPONSES.add(msg);
        }
    }

    static void call(Channel channel, int no, int delay) throws InterruptedException {
        channel.writeAndFlush(Frames.request(no, delay));
        String response = RESPONSES.poll(1, TimeUnit.SECONDS);   // 1초만 기다린다.
        System.out.println("요청 " + no + " -> 응답 " + response);
    }

    public static void main(String[] args) throws Exception {
        NioEventLoopGroup group = new NioEventLoopGroup(1);
        Channel channel = new Bootstrap()
                .group(group)
                .channel(NioSocketChannel.class)
                .handler(new ChannelInitializer<SocketChannel>() {
                    @Override
                    protected void initChannel(SocketChannel ch) {
                        Frames.add(ch.pipeline());
                        ch.pipeline().addLast(new QueueHandler());
                    }
                })
                .connect("localhost", 9060).sync().channel();
        call(channel, 1, 1500);   // 서버가 1.5초 뒤에 응답한다.
        call(channel, 2, 800);
        call(channel, 3, 800);
        channel.close().sync();
        group.shutdownGracefully();
    }
}
