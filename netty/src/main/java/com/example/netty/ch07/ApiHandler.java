package com.example.netty.ch07;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.codec.http.DefaultFullHttpResponse;
import io.netty.handler.codec.http.FullHttpRequest;
import io.netty.handler.codec.http.FullHttpResponse;
import io.netty.handler.codec.http.HttpHeaderNames;
import io.netty.handler.codec.http.HttpHeaderValues;
import io.netty.handler.codec.http.HttpMethod;
import io.netty.handler.codec.http.HttpResponseStatus;
import io.netty.handler.codec.http.HttpUtil;
import io.netty.handler.codec.http.HttpVersion;
import io.netty.handler.ssl.SslHandshakeCompletionEvent;
import io.netty.util.CharsetUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// 요청 하나를 받아 JSON으로 응답한다. 요청 본문은 HttpObjectAggregator가 이미 합쳐 두었다.
public class ApiHandler extends SimpleChannelInboundHandler<FullHttpRequest> {
    private static final Logger log = LoggerFactory.getLogger(ApiHandler.class);

    private int count; // 이 연결로 받은 요청 수. 핸들러를 연결마다 새로 만들므로 공유되지 않는다.

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, FullHttpRequest req) {
        log.info("[{}] {}번째 요청 {} {}", ctx.channel().id(), ++count, req.method(), req.uri());
        if (!req.decoderResult().isSuccess()) {
            send(ctx, req, HttpResponseStatus.BAD_REQUEST, "{\"error\":\"잘못된 HTTP 요청\"}");
        } else if (req.method() == HttpMethod.GET && "/health".equals(req.uri())) {
            send(ctx, req, HttpResponseStatus.OK, "{\"status\":\"UP\"}");
        } else if (req.method() == HttpMethod.POST && "/messages".equals(req.uri())) {
            int bytes = req.content().readableBytes();
            send(ctx, req, HttpResponseStatus.CREATED, "{\"received\":" + bytes + "}");
        } else {
            send(ctx, req, HttpResponseStatus.NOT_FOUND, "{\"error\":\"없는 주소\"}");
        }
    }

    private void send(ChannelHandlerContext ctx, FullHttpRequest req,
                      HttpResponseStatus status, String json) {
        ByteBuf body = Unpooled.copiedBuffer(json, CharsetUtil.UTF_8);
        FullHttpResponse res = new DefaultFullHttpResponse(HttpVersion.HTTP_1_1, status, body);
        res.headers().set(HttpHeaderNames.CONTENT_TYPE, "application/json; charset=UTF-8");
        // keep-alive 연결에서 클라이언트는 Content-Length로 응답의 끝을 안다.
        res.headers().setInt(HttpHeaderNames.CONTENT_LENGTH, body.readableBytes());

        if (HttpUtil.isKeepAlive(req)) {
            HttpUtil.setKeepAlive(res, true);   // HTTP/1.0 클라이언트도 알 수 있게 적는다
            ctx.writeAndFlush(res);
        } else {
            res.headers().set(HttpHeaderNames.CONNECTION, HttpHeaderValues.CLOSE);
            ctx.writeAndFlush(res).addListener(ChannelFutureListener.CLOSE);
        }
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) {
        log.info("[{}] 연결 종료, 처리한 요청 {}건", ctx.channel().id(), count);
    }

    // TLS를 켠 서버에서는 핸드셰이크가 끝나면 이 이벤트가 온다.
    @Override
    public void userEventTriggered(ChannelHandlerContext ctx, Object evt) {
        if (evt instanceof SslHandshakeCompletionEvent) {
            SslHandshakeCompletionEvent e = (SslHandshakeCompletionEvent) evt;
            log.info("[{}] TLS 핸드셰이크 {}", ctx.channel().id(), e.isSuccess() ? "성공" : "실패");
        }
        ctx.fireUserEventTriggered(evt);
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
        log.warn("[{}] 오류: {}", ctx.channel().id(), cause.toString());
        ctx.close();
    }
}
