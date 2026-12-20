package com.example.netty.ch02;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import java.net.InetSocketAddress;
import java.net.Socket;

// 이벤트 루프에서 sync() 로 전송 완료를 기다리면 예외가 난다. 인자: sync 또는 listener
public class SyncInLoopDemo {

    public static void main(String[] args) throws Exception {
        boolean sync = args.length == 0 || args[0].equals("sync");
        EventLoopGroup group = new NioEventLoopGroup(1);
        int port = ((InetSocketAddress) new ServerBootstrap().group(group)
                .channel(NioServerSocketChannel.class)
                .childHandler(new ChannelInitializer<SocketChannel>() {
                    @Override
                    protected void initChannel(SocketChannel ch) {
                        ch.pipeline().addLast(new ReplyHandler(sync));
                    }
                })
                .bind(0).sync().channel().localAddress()).getPort();   // main 스레드에서는 기다려도 된다.

        try (Socket socket = new Socket("localhost", port)) {
            socket.getOutputStream().write('A');
            System.out.println("클라이언트가 받은 값 " + socket.getInputStream().read());
        }
        group.shutdownGracefully().sync();
    }

    static class ReplyHandler extends ChannelInboundHandlerAdapter {
        private final boolean sync;

        ReplyHandler(boolean sync) {
            this.sync = sync;
        }

        @Override
        public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
            if (sync) {
                ctx.write(msg).sync();   // 전송할 스레드가 전송이 끝나기를 기다린다.
                ctx.flush();
            } else {
                // 전송이 끝나면 할 일을 등록하고 바로 돌아간다.
                ctx.writeAndFlush(msg).addListener((ChannelFutureListener) f ->
                        System.out.println("전송 완료 " + f.isSuccess()
                                + " " + Thread.currentThread().getName()));
            }
        }

        @Override
        public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
            System.out.println(cause);
            ctx.close();
        }
    }
}
