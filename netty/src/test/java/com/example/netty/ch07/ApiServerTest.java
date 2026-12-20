package com.example.netty.ch07;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.netty.bootstrap.Bootstrap;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.Channel;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.embedded.EmbeddedChannel;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.handler.codec.http.HttpObjectAggregator;
import io.netty.handler.codec.http.HttpServerCodec;
import io.netty.handler.ssl.SslContext;
import io.netty.handler.ssl.SslContextBuilder;
import io.netty.handler.ssl.SslHandler;
import io.netty.handler.ssl.util.SelfSignedCertificate;
import io.netty.util.CharsetUtil;
import java.net.InetSocketAddress;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;

class ApiServerTest {

    // 요청 바이트를 실제 서버와 같은 파이프라인에 넣고 첫 응답을 문자열로 돌려준다.
    private static String request(String method, String uri, int bodySize) {
        EmbeddedChannel ch = new EmbeddedChannel(new HttpServerCodec(),
            new HttpObjectAggregator(ApiServer.MAX_BODY), new ApiHandler());
        String head = method + " " + uri + " HTTP/1.1\r\nHost: localhost\r\n"
            + "Content-Length: " + bodySize + "\r\n\r\n";
        ch.writeInbound(Unpooled.copiedBuffer(head, CharsetUtil.US_ASCII),
            Unpooled.wrappedBuffer(new byte[bodySize]));
        StringBuilder res = new StringBuilder();
        for (ByteBuf buf = ch.readOutbound(); buf != null; buf = ch.readOutbound()) {
            res.append(buf.toString(CharsetUtil.UTF_8));
            buf.release();
        }
        ch.finishAndReleaseAll();
        return res.toString();
    }

    @Test
    void 상태를_JSON으로_응답한다() {
        String res = request("GET", "/health", 0);
        assertTrue(res.startsWith("HTTP/1.1 200 OK"), res);
        assertTrue(res.endsWith("{\"status\":\"UP\"}"), res);
    }

    @Test
    void 본문이_최대_크기를_넘으면_413으로_응답한다() {
        String ok = request("POST", "/messages", ApiServer.MAX_BODY);
        String tooLarge = request("POST", "/messages", ApiServer.MAX_BODY + 1);
        assertTrue(ok.startsWith("HTTP/1.1 201 Created"), ok);
        assertTrue(tooLarge.startsWith("HTTP/1.1 413 "), tooLarge);
    }

    // Netty 4.1은 호스트 이름을 기본으로 검증하지 않는다.
    @Test
    void 호스트_이름은_검증을_켰을_때만_확인한다() throws Exception {
        SelfSignedCertificate cert = new SelfSignedCertificate("other.lab.test");
        NioEventLoopGroup group = new NioEventLoopGroup(1);
        try {
            SslContext server =
                SslContextBuilder.forServer(cert.certificate(), cert.privateKey()).build();
            Channel ch = ApiServer.start(group, group, 0, server);
            int port = ((InetSocketAddress) ch.localAddress()).getPort();
            assertTrue(handshake(group, cert, port, null));
            assertFalse(handshake(group, cert, port, "HTTPS"));
        } finally {
            group.shutdownGracefully(0, 1, TimeUnit.SECONDS).sync();
            cert.delete();
        }
    }

    private static boolean handshake(NioEventLoopGroup group, SelfSignedCertificate cert, int port,
                                     String algorithm) throws Exception {
        SslContextBuilder b = SslContextBuilder.forClient().trustManager(cert.certificate());
        if (algorithm != null) {
            b.endpointIdentificationAlgorithm(algorithm);
        }
        SslContext ssl = b.build();
        Channel ch = new Bootstrap().group(group).channel(NioSocketChannel.class)
            .handler(new ChannelInitializer<SocketChannel>() {
                @Override
                protected void initChannel(SocketChannel c) {
                    c.pipeline().addLast(ssl.newHandler(c.alloc(), "localhost", port));
                }
            }).connect("localhost", port).sync().channel();
        boolean ok = ch.pipeline().get(SslHandler.class).handshakeFuture().await().isSuccess();
        ch.close().sync();
        return ok;
    }
}
