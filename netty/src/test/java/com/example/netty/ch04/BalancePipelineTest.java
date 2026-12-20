package com.example.netty.ch04;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.embedded.EmbeddedChannel;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class BalancePipelineTest {

    // 업무 핸들러만 넣고 문자열로 시험한다.
    @Test
    void 잔액을_응답한다() {
        EmbeddedChannel channel = new EmbeddedChannel(new BalanceHandler());
        channel.writeInbound("BAL 110-001");              // 요청이 들어온 것처럼 넣는다.
        assertEquals("OK 50000\n", channel.readOutbound());   // 나간 값을 꺼낸다.
        assertNull(channel.readOutbound());               // 응답은 하나뿐이다.
    }

    // 예외 처리 핸들러가 없으면 writeInbound 가 예외를 다시 던진다.
    @Test
    void 없는_계좌는_예외가_발생한다() {
        EmbeddedChannel channel = new EmbeddedChannel(new BalanceHandler());
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> channel.writeInbound("BAL 999-999"));
        assertEquals("없는 계좌: 999-999", e.getMessage());
    }

    // 서버와 같은 파이프라인 전체를 바이트로 시험한다.
    @Test
    void 오류를_응답하고_연결은_유지한다() {
        EmbeddedChannel channel = new EmbeddedChannel();
        PipelineServer.build(channel.pipeline(), true);
        channel.writeInbound(Unpooled.copiedBuffer("BAL 999-999\n", StandardCharsets.UTF_8));
        ByteBuf reply = channel.readOutbound();
        assertEquals("ERR 없는 계좌: 999-999\n", reply.toString(StandardCharsets.UTF_8));
        reply.release();
        assertTrue(channel.isOpen());
        channel.finishAndReleaseAll();
    }
}
