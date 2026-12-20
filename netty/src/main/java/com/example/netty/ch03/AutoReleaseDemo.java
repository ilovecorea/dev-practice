package com.example.netty.ch03;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import java.net.InetSocketAddress;
import java.net.Socket;

// SimpleChannelInboundHandler 에서 받은 버퍼를 그대로 응답으로 보낸다. 인자: wrong 또는 retain
public class AutoReleaseDemo {

    public static void main(String[] args) throws Exception {
        boolean retain = args.length > 0 && args[0].equals("retain");
        EventLoopGroup group = new NioEventLoopGroup(1);
        int port = ((InetSocketAddress) new ServerBootstrap().group(group)
                .channel(NioServerSocketChannel.class)
                .childHandler(new ChannelInitializer<SocketChannel>() {
                    @Override
                    protected void initChannel(SocketChannel ch) {
                        ch.pipeline().addLast(new EchoHandler(retain));
                    }
                })
                .bind(0).sync().channel().localAddress()).getPort();

        try (Socket socket = new Socket("localhost", port)) {
            for (char c = 'A'; c <= 'B'; c++) {   // A 와 B 를 차례로 보낸다.
                socket.getOutputStream().write(c);
                System.out.println("클라이언트가 받은 값 " + (char) socket.getInputStream().read());
            }
        }
        group.shutdownGracefully().sync();
    }

    static class EchoHandler extends SimpleChannelInboundHandler<ByteBuf> {
        private final boolean retain;

        EchoHandler(boolean retain) {
            this.retain = retain;
        }

        @Override
        protected void channelRead0(ChannelHandlerContext ctx, ByteBuf msg) {
            // 전송한 뒤 한 번, channelRead0 이 끝난 뒤 한 번 해제된다. 그래서 하나를 늘려 둔다.
            ctx.writeAndFlush(retain ? msg.retain() : msg);
        }

        @Override
        public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
            System.out.println("서버 오류 " + cause);
        }
    }
}
