package com.example.netty.ch06;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.util.concurrent.Future;
import io.netty.util.concurrent.Promise;
import io.netty.util.concurrent.ScheduledFuture;
import java.nio.channels.ClosedChannelException;
import java.util.ArrayList;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// 요청을 보내고, 응답이 오면 거래 고유번호로 요청을 찾아 결과를 넣는다. 연결마다 하나씩 만든다.
public class PendingHandler extends SimpleChannelInboundHandler<String> {

    private static final Logger log = LoggerFactory.getLogger(PendingHandler.class);

    private final Map<String, Promise<String>> pending = new ConcurrentHashMap<>();
    private volatile ChannelHandlerContext ctx;

    @Override
    public void handlerAdded(ChannelHandlerContext ctx) {
        this.ctx = ctx;
    }

    // 어느 스레드에서 호출해도 된다. 응답을 기다리지 않고 바로 돌아온다.
    Future<String> send(String message, long timeoutMillis) {
        String no = message.substring(0, 10);
        Promise<String> promise = ctx.executor().newPromise();
        if (pending.putIfAbsent(no, promise) != null) {
            return promise.setFailure(new IllegalStateException("거래 고유번호 중복: " + no));
        }
        ScheduledFuture<?> timer = ctx.executor().schedule(() -> {
            promise.tryFailure(new TimeoutException("응답 시간 초과: " + no));
        }, timeoutMillis, TimeUnit.MILLISECONDS);
        promise.addListener(done -> {          // 성공, 시간 초과, 연결 끊김에 모두 실행된다.
            pending.remove(no, promise);       // 지우지 않으면 맵이 계속 커진다.
            timer.cancel(false);
        });
        ctx.writeAndFlush(message).addListener(sent -> {
            if (!sent.isSuccess()) {
                promise.tryFailure(sent.cause());   // 보내지 못했으면 바로 실패로 끝낸다.
            }
        });
        return promise;
    }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, String msg) {
        Promise<String> promise = pending.get(msg.substring(0, 10));
        if (promise == null || !promise.trySuccess(msg)) {
            log.warn("짝이 없는 응답(늦게 온 응답): {}", msg);
        }
    }

    // 연결이 끊기면 응답이 올 수 없으므로 기다리던 요청을 모두 실패로 끝낸다.
    @Override
    public void channelInactive(ChannelHandlerContext ctx) {
        for (Promise<String> promise : new ArrayList<>(pending.values())) {
            promise.tryFailure(new ClosedChannelException());
        }
        ctx.fireChannelInactive();
    }

    int pendingCount() {
        return pending.size();
    }
}
