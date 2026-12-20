package com.example.netty.ch06;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.channel.group.ChannelGroup;
import io.netty.channel.group.DefaultChannelGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.util.concurrent.GlobalEventExecutor;
import java.util.concurrent.TimeUnit;

// 대외 기관 역할의 모의 서버. 요청에 적힌 시간(ms)만큼 기다렸다가 응답한다.
// 전문: 길이(2바이트 이진) + 거래 고유번호(10자리) + 대기 시간(4자리)
public class MockServer {

    private final EventLoopGroup group = new NioEventLoopGroup(2);
    private final ChannelGroup clients = new DefaultChannelGroup(GlobalEventExecutor.INSTANCE);
    private Channel server;

    void start(int port) throws InterruptedException {
        server = new ServerBootstrap()
                .group(group)
                .channel(NioServerSocketChannel.class)
                .childHandler(new ChannelInitializer<SocketChannel>() {
                    @Override
                    protected void initChannel(SocketChannel ch) {
                        clients.add(ch);
                        Frames.add(ch.pipeline());
                        ch.pipeline().addLast(new DelayHandler());
                    }
                })
                .bind(port).sync().channel();
    }

    // 포트를 닫고 접속한 연결도 모두 끊는다.
    void stop() throws InterruptedException {
        server.close().sync();
        clients.close().sync();
    }

    void shutdown() {
        group.shutdownGracefully(0, 1, TimeUnit.SECONDS);
    }

    static class DelayHandler extends SimpleChannelInboundHandler<String> {
        @Override
        protected void channelRead0(ChannelHandlerContext ctx, String msg) {
            String no = msg.substring(0, 10);
            int delay = Integer.parseInt(msg.substring(10, 14));
            // Thread.sleep 을 쓰면 이벤트 루프가 막히므로 예약한다.
            ctx.executor().schedule(() -> {
                ctx.writeAndFlush(no + "OK");
            }, delay, TimeUnit.MILLISECONDS);
        }
    }

    public static void main(String[] args) throws Exception {
        MockServer mock = new MockServer();
        mock.start(9060);
        System.out.println("모의 서버 시작 9060");
        mock.server.closeFuture().sync();
    }
}
