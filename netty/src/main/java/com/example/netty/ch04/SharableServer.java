package com.example.netty.ch04;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import java.util.concurrent.atomic.AtomicInteger;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// 연결 수를 세는 핸들러 하나를 모든 연결이 함께 쓴다. 인자: plain(기본) 또는 sharable
public class SharableServer {

    private static final Logger log = LoggerFactory.getLogger(SharableServer.class);

    // 표시가 없으므로 파이프라인 하나에만 등록할 수 있다.
    static class PlainCounter extends ChannelInboundHandlerAdapter {
        private final AtomicInteger count = new AtomicInteger();   // 여러 스레드가 함께 바꾼다.

        @Override
        public void channelActive(ChannelHandlerContext ctx) {
            log.info("연결 {}개째", count.incrementAndGet());
            ctx.fireChannelActive();
        }
    }

    // 함께 써도 된다고 표시한다. 필드는 AtomicInteger 라서 여러 스레드가 바꿔도 안전하다.
    @ChannelHandler.Sharable
    static class SharableCounter extends PlainCounter {
    }

    public static void main(String[] args) throws Exception {
        boolean sharable = args.length > 0 && "sharable".equals(args[0]);
        ChannelHandler counter = sharable ? new SharableCounter() : new PlainCounter();
        EventLoopGroup boss = new NioEventLoopGroup(1);
        EventLoopGroup worker = new NioEventLoopGroup();
        try {
            Channel server = new ServerBootstrap()
                    .group(boss, worker)
                    .channel(NioServerSocketChannel.class)
                    .childHandler(new ChannelInitializer<SocketChannel>() {
                        @Override
                        protected void initChannel(SocketChannel ch) {
                            ch.pipeline().addLast(counter);   // 같은 객체를 매번 등록한다.
                        }
                    })
                    .bind(9041).sync().channel();
            log.info("서버 시작 9041, {}", counter.getClass().getSimpleName());
            server.closeFuture().sync();
        } finally {
            worker.shutdownGracefully();
            boss.shutdownGracefully();
        }
    }
}
