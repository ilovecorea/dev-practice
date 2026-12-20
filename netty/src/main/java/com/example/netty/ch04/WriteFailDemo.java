package com.example.netty.ch04;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import java.net.Socket;

// StringEncoder 를 빠뜨리고 문자열을 보낸다. 연결을 한 번 받고 스스로 끝난다.
public class WriteFailDemo {

    static class HelloHandler extends ChannelInboundHandlerAdapter {
        @Override
        public void channelActive(ChannelHandlerContext ctx) {
            System.out.println("1) 결과를 확인하지 않고 보낸다");
            ctx.writeAndFlush("안녕하세요");

            System.out.println("2) 리스너로 결과를 확인한다");
            ctx.writeAndFlush("안녕하세요").addListener(future ->
                    System.out.println("   성공 " + future.isSuccess() + ", " + future.cause()));

            System.out.println("3) 실패하면 exceptionCaught 로 보낸다");
            ctx.writeAndFlush("안녕하세요")
                    .addListener(ChannelFutureListener.FIRE_EXCEPTION_ON_FAILURE);
        }

        @Override
        public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
            System.out.println("   exceptionCaught " + cause.getClass().getSimpleName());
            ctx.close();
        }
    }

    public static void main(String[] args) throws Exception {
        EventLoopGroup group = new NioEventLoopGroup(1);
        new ServerBootstrap()
                .group(group)
                .channel(NioServerSocketChannel.class)
                .childHandler(new ChannelInitializer<SocketChannel>() {
                    @Override
                    protected void initChannel(SocketChannel ch) {
                        ch.pipeline().addLast(new HelloHandler());   // 인코더가 없다.
                    }
                })
                .bind(9042).sync();
        try (Socket socket = new Socket("localhost", 9042)) {
            System.out.println("클라이언트가 받은 값: " + socket.getInputStream().read());
        }
        group.shutdownGracefully();
    }
}
