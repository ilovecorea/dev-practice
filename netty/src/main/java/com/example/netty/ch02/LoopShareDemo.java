package com.example.netty.ch02;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.util.concurrent.DefaultThreadFactory;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

// 이벤트 루프 2개로 연결 5개를 처리하며, 연결마다 어느 스레드가 맡는지 출력한다.
public class LoopShareDemo {

    public static void main(String[] args) throws Exception {
        EventLoopGroup boss = new NioEventLoopGroup(1, new DefaultThreadFactory("boss"));
        EventLoopGroup worker = new NioEventLoopGroup(2, new DefaultThreadFactory("worker"));
        int port = ((InetSocketAddress) new ServerBootstrap().group(boss, worker)
                .channel(NioServerSocketChannel.class)
                .childHandler(new ChannelInitializer<SocketChannel>() {
                    @Override
                    protected void initChannel(SocketChannel ch) {
                        ch.pipeline().addLast(new ThreadNameHandler());
                    }
                })
                .bind(0).sync().channel().localAddress()).getPort();

        List<Socket> sockets = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            sockets.add(new Socket("localhost", port));
        }
        for (int round = 1; round <= 2; round++) {
            System.out.println("--- " + round + "번째 요청");
            for (int i = 1; i <= 5; i++) {
                Socket socket = sockets.get(i - 1);
                socket.getOutputStream().write(i);
                socket.getInputStream().read();   // 응답을 받은 뒤 다음 연결로 보낸다.
            }
        }
        for (Socket socket : sockets) {
            socket.close();
        }
        worker.shutdownGracefully();
        boss.shutdownGracefully();
    }

    static class ThreadNameHandler extends ChannelInboundHandlerAdapter {
        @Override
        public void channelRead(ChannelHandlerContext ctx, Object msg) {
            int no = ((ByteBuf) msg).getByte(0);
            System.out.println("연결 " + no + " -> " + Thread.currentThread().getName());
            ctx.writeAndFlush(msg);
        }
    }
}
