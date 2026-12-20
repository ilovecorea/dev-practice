package com.example.netty.ch07;

import io.netty.bootstrap.Bootstrap;
import io.netty.buffer.Unpooled;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.handler.codec.http.DefaultFullHttpRequest;
import io.netty.handler.codec.http.FullHttpResponse;
import io.netty.handler.codec.http.HttpClientCodec;
import io.netty.handler.codec.http.HttpHeaderNames;
import io.netty.handler.codec.http.HttpMethod;
import io.netty.handler.codec.http.HttpObjectAggregator;
import io.netty.handler.codec.http.FullHttpRequest;
import io.netty.handler.codec.http.HttpVersion;
import io.netty.handler.ssl.SslContext;
import io.netty.handler.ssl.SslContextBuilder;
import io.netty.handler.ssl.SslHandler;
import io.netty.util.CharsetUtil;
import java.io.File;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// TlsClient <포트> <CA 파일 | default> <default | verify>
public class TlsClient {
    private static final Logger log = LoggerFactory.getLogger(TlsClient.class);
    private static final String HOST = "localhost";

    public static void main(String[] args) throws Exception {
        int port = Integer.parseInt(args[0]);
        SslContextBuilder builder = SslContextBuilder.forClient();
        if (!"default".equals(args[1])) {
            builder.trustManager(new File(args[1]));        // 이 CA가 서명한 인증서만 믿는다
        }
        if ("verify".equals(args[2])) {
            builder.endpointIdentificationAlgorithm("HTTPS"); // 호스트 이름 검증을 켠다
        }
        SslContext ssl = builder.build();

        NioEventLoopGroup group = new NioEventLoopGroup(1);
        try {
            Channel ch = new Bootstrap().group(group).channel(NioSocketChannel.class)
                .handler(new ChannelInitializer<SocketChannel>() {
                    @Override
                    protected void initChannel(SocketChannel c) {
                        // 호스트와 포트를 넘겨야 서버 이름을 보내고(SNI) 인증서의 이름과 비교한다
                        c.pipeline().addLast(ssl.newHandler(c.alloc(), HOST, port));
                        c.pipeline().addLast(new HttpClientCodec());
                        c.pipeline().addLast(new HttpObjectAggregator(65536));
                        c.pipeline().addLast(new PrintHandler());
                    }
                }).connect(HOST, port).sync().channel();

            // 핸드셰이크가 실패하면 원인 예외를 한 줄씩 출력하고 끝낸다.
            SslHandler handler = ch.pipeline().get(SslHandler.class);
            if (!handler.handshakeFuture().await().isSuccess()) {
                for (Throwable t = handler.handshakeFuture().cause(); t != null; t = t.getCause()) {
                    log.error("핸드셰이크 실패: {}", t.toString());
                }
                return;
            }
            log.info("핸드셰이크 성공: {} {}", handler.engine().getSession().getProtocol(),
                handler.engine().getSession().getCipherSuite());

            FullHttpRequest req = new DefaultFullHttpRequest(
                HttpVersion.HTTP_1_1, HttpMethod.GET, "/health", Unpooled.EMPTY_BUFFER);
            req.headers().set(HttpHeaderNames.HOST, HOST);
            req.headers().set(HttpHeaderNames.CONNECTION, "close");
            ch.writeAndFlush(req);
            ch.closeFuture().sync();
        } finally {
            group.shutdownGracefully(0, 1, TimeUnit.SECONDS).sync();
        }
    }

    private static class PrintHandler extends SimpleChannelInboundHandler<FullHttpResponse> {
        @Override
        protected void channelRead0(ChannelHandlerContext ctx, FullHttpResponse res) {
            log.info("응답: {} {}", res.status(), res.content().toString(CharsetUtil.UTF_8));
        }

        @Override
        public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
            ctx.close();    // 핸드셰이크 오류는 main에서 handshakeFuture로 출력한다
        }
    }
}
