package com.example.netty.ch01;

import io.netty.bootstrap.Bootstrap;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import java.nio.charset.StandardCharsets;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// 에코 서버에 한 번 보내고, 응답을 받으면 연결을 닫는다.
public class EchoClient {

    private static final Logger log = LoggerFactory.getLogger(EchoClient.class);

    public static void main(String[] args) throws Exception {
        String text = args.length > 0 ? args[0] : "안녕하세요 Netty";
        EventLoopGroup group = new NioEventLoopGroup(1);   // 클라이언트에는 그룹이 하나만 있으면 된다.
        try {
            Bootstrap bootstrap = new Bootstrap()
                    .group(group)
                    .channel(NioSocketChannel.class)
                    .handler(new ChannelInitializer<SocketChannel>() {
                        @Override
                        protected void initChannel(SocketChannel ch) {
                            ch.pipeline().addLast(new ReplyHandler());
                        }
                    });
            Channel channel = bootstrap.connect("localhost", 9001).sync().channel();
            channel.writeAndFlush(Unpooled.copiedBuffer(text, StandardCharsets.UTF_8));
            log.info("보냄 [{}]", text);
            channel.closeFuture().sync();
        } finally {
            group.shutdownGracefully().sync();
        }
    }

    static class ReplyHandler extends SimpleChannelInboundHandler<ByteBuf> {
        @Override
        protected void channelRead0(ChannelHandlerContext ctx, ByteBuf msg) {
            log.info("받음 [{}]", msg.toString(StandardCharsets.UTF_8));
            ctx.close();
        }
    }
}
