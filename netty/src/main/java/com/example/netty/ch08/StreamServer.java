package com.example.netty.ch08;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.PooledByteBufAllocator;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.WriteBufferWaterMark;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.util.internal.PlatformDependent;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// StreamServer <포트> <naive | flow>: 접속한 클라이언트에 64MB를 보낸다.
public class StreamServer {
    private static final Logger log = LoggerFactory.getLogger(StreamServer.class);
    private static final int CHUNK = 64 * 1024;
    private static final int COUNT = 1024;      // 64KB * 1024 = 64MB

    public static void main(String[] args) throws Exception {
        boolean flow = "flow".equals(args[1]);
        EventLoopGroup boss = new NioEventLoopGroup(1);
        EventLoopGroup worker = new NioEventLoopGroup();
        new ServerBootstrap().group(boss, worker).channel(NioServerSocketChannel.class)
            .childOption(ChannelOption.WRITE_BUFFER_WATER_MARK,
                new WriteBufferWaterMark(256 * 1024, 512 * 1024))   // low, high
            .childHandler(new ChannelInitializer<SocketChannel>() {
                @Override
                protected void initChannel(SocketChannel ch) {
                    ch.pipeline().addLast(flow ? new FlowHandler() : new NaiveHandler());
                }
            }).bind(Integer.parseInt(args[0])).sync();
        log.info("서버 시작: {} {}", args[0], args[1]);
        boss.next().scheduleAtFixedRate(StreamServer::logMemory, 2, 2, TimeUnit.SECONDS);
    }

    // used: 해제되지 않은 버퍼의 크기, reserved: 풀이 확보한 메모리, limit: 한도
    private static void logMemory() {
        log.info("다이렉트 메모리 used={}KB reserved={}KB limit={}KB",
            PooledByteBufAllocator.DEFAULT.pinnedDirectMemory() >> 10,
            PooledByteBufAllocator.DEFAULT.metric().usedDirectMemory() >> 10,
            PlatformDependent.maxDirectMemory() >> 10);
    }

    // 문제: 상대가 읽는 속도를 확인하지 않고 64MB를 모두 쓴다.
    static class NaiveHandler extends ChannelInboundHandlerAdapter {
        @Override
        public void channelActive(ChannelHandlerContext ctx) {
            for (int i = 0; i < COUNT; i++) {
                ctx.write(ctx.alloc().directBuffer(CHUNK).writeZero(CHUNK));
            }
            ctx.writeAndFlush(Unpooled.EMPTY_BUFFER).addListener(ChannelFutureListener.CLOSE);
            log.info("모두 썼다. 소켓으로 나가지 못한 데이터 {}KB",
                ctx.channel().unsafe().outboundBuffer().totalPendingWriteBytes() >> 10);
        }

        @Override
        public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
            log.error("오류: {}", cause.toString());
            ctx.close();
        }
    }

    // 해결: 쓸 수 있을 때만 쓰고, 밀린 데이터가 low 아래로 줄면 이어서 쓴다.
    static class FlowHandler extends ChannelInboundHandlerAdapter {
        private int sent;

        @Override
        public void channelActive(ChannelHandlerContext ctx) {
            writeWhileWritable(ctx);
        }

        @Override
        public void channelWritabilityChanged(ChannelHandlerContext ctx) {
            writeWhileWritable(ctx);
            ctx.fireChannelWritabilityChanged();
        }

        private void writeWhileWritable(ChannelHandlerContext ctx) {
            while (sent < COUNT && ctx.channel().isWritable()) {
                sent++;
                ByteBuf buf = ctx.alloc().directBuffer(CHUNK).writeZero(CHUNK);
                if (sent == COUNT) {
                    log.info("마지막 조각을 썼다");
                    ctx.writeAndFlush(buf).addListener(ChannelFutureListener.CLOSE);
                } else {
                    ctx.writeAndFlush(buf);
                }
            }
        }
    }
}
