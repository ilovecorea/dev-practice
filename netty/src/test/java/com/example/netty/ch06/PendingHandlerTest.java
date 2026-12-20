package com.example.netty.ch06;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.netty.channel.embedded.EmbeddedChannel;
import io.netty.util.concurrent.Future;
import java.nio.channels.ClosedChannelException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PendingHandlerTest {

    private final PendingHandler handler = new PendingHandler();
    private EmbeddedChannel channel;

    @BeforeEach
    void setUp() {
        channel = new EmbeddedChannel(handler);
        channel.freezeTime();          // 시계를 멈추고 advanceTimeBy 로만 시간을 보낸다.
    }

    @Test
    void 순서가_바뀌어도_번호로_짝짓는다() {
        Future<String> first = handler.send("0000000001", 1000);
        Future<String> second = handler.send("0000000002", 1000);
        channel.writeInbound("0000000002B");
        assertFalse(first.isDone());
        assertEquals("0000000002B", second.getNow());
        channel.writeInbound("0000000001A");
        assertEquals("0000000001A", first.getNow());
        assertEquals(0, handler.pendingCount());
    }

    @Test
    void 시간이_지나면_실패하고_늦은_응답은_버린다() {
        Future<String> first = handler.send("0000000001", 1000);
        channel.advanceTimeBy(1000, TimeUnit.MILLISECONDS);
        channel.runScheduledPendingTasks();
        assertTrue(first.cause() instanceof TimeoutException);
        assertEquals(0, handler.pendingCount());
        channel.writeInbound("0000000001A");   // 예외 없이 로그만 남긴다.
        assertTrue(first.cause() instanceof TimeoutException);
    }

    @Test
    void 연결이_끊기면_기다리던_요청을_모두_실패로_끝낸다() {
        Future<String> first = handler.send("0000000001", 1000);
        Future<String> second = handler.send("0000000002", 1000);
        channel.close();
        assertTrue(first.cause() instanceof ClosedChannelException);
        assertTrue(second.cause() instanceof ClosedChannelException);
        assertEquals(0, handler.pendingCount());
    }
}
