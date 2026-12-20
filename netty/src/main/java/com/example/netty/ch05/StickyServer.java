package com.example.netty.ch05;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import java.nio.charset.Charset;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// 디코더 없이 channelRead 에 들어오는 데이터를 그대로 출력한다. Ctrl+C 로 끝낸다.
public class StickyServer {

    private static final Logger log = LoggerFactory.getLogger(StickyServer.class);

    static class PrintHandler extends SimpleChannelInboundHandler<ByteBuf> {
        private int count;

        @Override
        protected void channelRead0(ChannelHandlerContext ctx, ByteBuf msg) {
            log.info("channelRead {}번째 {}바이트 [{}]", ++count, msg.readableBytes(),
                    msg.toString(Charset.forName("EUC-KR")));
        }
    }

    public static void main(String[] args) throws Exception {
        EventLoopGroup boss = new NioEventLoopGroup(1);
        EventLoopGroup worker = new NioEventLoopGroup();
        try {
            ServerBootstrap bootstrap = new ServerBootstrap()
                    .group(boss, worker)
                    .channel(NioServerSocketChannel.class)
                    .childHandler(new ChannelInitializer<SocketChannel>() {
                        @Override
                        protected void initChannel(SocketChannel ch) {
                            ch.pipeline().addLast(new PrintHandler());
                        }
                    });
            log.info("서버 시작 9050");
            bootstrap.bind(9050).sync().channel().closeFuture().sync();
        } finally {
            worker.shutdownGracefully();
            boss.shutdownGracefully();
        }
    }
}
