package com.example.netty.ch06;

import io.netty.bootstrap.Bootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.util.concurrent.Future;
import java.net.ConnectException;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// 연결이 끊기거나 접속에 실패하면 1, 2, 4초로 간격을 늘려 다시 접속한다.
public class ReconnectClient {

    private static final Logger log = LoggerFactory.getLogger(ReconnectClient.class);
    private static final long FIRST_DELAY = 1;
    private static final long MAX_DELAY = 30;

    private final EventLoopGroup group;
    private final Bootstrap bootstrap;
    private long delay = FIRST_DELAY;
    private volatile Channel channel;      // 연결이 없으면 null
    private volatile boolean closed;       // 일부러 닫았으면 다시 접속하지 않는다.

    ReconnectClient(EventLoopGroup group, String host, int port) {
        this.group = group;
        this.bootstrap = new Bootstrap()
                .group(group)
                .channel(NioSocketChannel.class)
                .remoteAddress(host, port)
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, 2000)
                .handler(new ChannelInitializer<SocketChannel>() {
                    @Override
                    protected void initChannel(SocketChannel ch) {
                        Frames.add(ch.pipeline());
                        ch.pipeline().addLast(new PendingHandler());   // 연결마다 새로 만든다.
                    }
                });
    }

    void connect() {
        if (closed) {
            return;
        }
        bootstrap.connect().addListener((ChannelFuture f) -> {
            if (!f.isSuccess()) {
                log.warn("접속 실패: {}", f.cause().getMessage());
                scheduleReconnect();
                return;
            }
            log.info("접속 성공");
            channel = f.channel();
            if (closed) {                                     // 접속하는 사이에 close() 됐다.
                f.channel().close();
                return;
            }
            delay = FIRST_DELAY;                              // 성공하면 간격을 되돌린다.
            f.channel().closeFuture().addListener(c -> {      // 끊기면 실행된다.
                channel = null;
                if (!closed) {
                    log.warn("연결 끊김");
                    scheduleReconnect();
                }
            });
        });
    }

    private void scheduleReconnect() {
        log.info("{}초 뒤에 다시 접속", delay);
        group.schedule(this::connect, delay, TimeUnit.SECONDS);   // 스레드를 막지 않는다.
        delay = Math.min(delay * 2, MAX_DELAY);
    }

    // 연결이 없으면 기다리지 않고 바로 실패를 돌려준다.
    Future<String> send(String message, long timeoutMillis) {
        Channel ch = channel;
        if (ch == null) {
            return group.next().newFailedFuture(new ConnectException("연결이 없음"));
        }
        return ch.pipeline().get(PendingHandler.class).send(message, timeoutMillis);
    }

    void close() {
        closed = true;
        Channel ch = channel;
        if (ch != null) {
            ch.close();
        }
    }
}
