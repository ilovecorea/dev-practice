package com.example.netty.ch03;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.PooledByteBufAllocator;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;

// 받은 데이터의 크기만 세고 응답하는 서버. 인자: leak, release, simple
public class LeakServer {

    public static void main(String[] args) throws Exception {
        String mode = args.length > 0 ? args[0] : "leak";
        EventLoopGroup group = new NioEventLoopGroup(1);
        int port = ((InetSocketAddress) new ServerBootstrap().group(group)
                .channel(NioServerSocketChannel.class)
                .childHandler(new ChannelInitializer<SocketChannel>() {
                    @Override
                    protected void initChannel(SocketChannel ch) {
                        ch.pipeline().addLast(handler(mode));
                    }
                })
                .bind(0).sync().channel().localAddress()).getPort();

        byte[] request = new byte[1024];
        try (Socket socket = new Socket("localhost", port)) {
            for (int i = 1; i <= 100_000; i++) {
                socket.getOutputStream().write(request);
                socket.getInputStream().read();   // 응답 1바이트
                if (i % 20_000 == 0) {
                    System.out.printf("요청 %6d건, direct 메모리 %3d MB%n", i,
                            PooledByteBufAllocator.DEFAULT.metric().usedDirectMemory() >> 20);
                }
            }
        } catch (IOException e) {
            System.out.println("클라이언트 오류 " + e);
        } finally {
            group.shutdownGracefully().sync();
        }
    }

    static ChannelHandler handler(String mode) {
        switch (mode) {
            case "release": return new ReleaseHandler();
            case "simple": return new AutoReleaseHandler();
            default: return new ForgetHandler();
        }
    }

    static void reply(ChannelHandlerContext ctx) {
        ctx.writeAndFlush(ctx.alloc().buffer(1).writeByte(1));   // 보낸 버퍼는 Netty 가 해제한다.
    }

    // 잘못된 코드: 받은 버퍼를 해제하지 않고 다음 핸들러로 넘기지도 않는다.
    static class ForgetHandler extends ChannelInboundHandlerAdapter {
        @Override
        public void channelRead(ChannelHandlerContext ctx, Object msg) {
            ByteBuf buf = (ByteBuf) msg;
            buf.skipBytes(buf.readableBytes());
            reply(ctx);
        }
    }

    // 고친 코드 1: finally 에서 직접 해제한다.
    static class ReleaseHandler extends ChannelInboundHandlerAdapter {
        @Override
        public void channelRead(ChannelHandlerContext ctx, Object msg) {
            ByteBuf buf = (ByteBuf) msg;
            try {
                buf.skipBytes(buf.readableBytes());
                reply(ctx);
            } finally {
                buf.release();
            }
        }
    }

    // 고친 코드 2: channelRead0 이 끝나면 SimpleChannelInboundHandler 가 해제한다.
    static class AutoReleaseHandler extends SimpleChannelInboundHandler<ByteBuf> {
        @Override
        protected void channelRead0(ChannelHandlerContext ctx, ByteBuf msg) {
            msg.skipBytes(msg.readableBytes());
            reply(ctx);
        }
    }
}
