package com.example.netty.ch05;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// 이체 전문을 받아 응답하는 서버. Ctrl+C 로 끝낸다.
public class TransferServer {

    private static final Logger log = LoggerFactory.getLogger(TransferServer.class);

    // 전문의 경계, 길이 헤더, 문자 집합은 앞의 핸들러가 처리하므로 객체만 다룬다.
    static class TransferHandler extends SimpleChannelInboundHandler<Transfer> {
        @Override
        protected void channelRead0(ChannelHandlerContext ctx, Transfer req) {
            log.info("요청 {}", req);
            ctx.writeAndFlush(new Transfer("0210", req.no, req.account, req.amount, req.name));
        }

        @Override
        public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
            log.error("{} 연결을 닫는다: {}", ctx.channel().remoteAddress(), cause.toString());
            ctx.close();   // 다음 전문이 어디서 시작하는지 알 수 없으므로 닫는다.
        }
    }

    static void build(ChannelPipeline p) {
        p.addLast(new AsciiLengthFrameDecoder(1024, 4));   // 받기: 전문 한 건씩 자르기
        p.addLast(new AsciiLengthPrepender());             // 보내기: 길이 헤더 붙이기
        p.addLast(new TransferCodec());                    // 본문과 Transfer 바꾸기
        p.addLast(new TransferHandler());                  // 업무 처리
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
                            build(ch.pipeline());
                        }
                    });
            log.info("이체 서버 시작 9051");
            bootstrap.bind(9051).sync().channel().closeFuture().sync();
        } finally {
            worker.shutdownGracefully();
            boss.shutdownGracefully();
        }
    }
}
