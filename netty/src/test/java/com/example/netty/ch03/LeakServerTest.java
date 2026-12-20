package com.example.netty.ch03;

import static org.junit.jupiter.api.Assertions.assertEquals;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.embedded.EmbeddedChannel;
import org.junit.jupiter.api.Test;

class LeakServerTest {

    @Test
    void 해제하지_않는_핸들러는_참조_카운트가_남는다() {
        assertEquals(1, refCntAfterRead("leak"));
    }

    @Test
    void 고친_핸들러는_참조_카운트가_0이_된다() {
        assertEquals(0, refCntAfterRead("release"));
        assertEquals(0, refCntAfterRead("simple"));
    }

    static int refCntAfterRead(String mode) {
        EmbeddedChannel channel = new EmbeddedChannel(LeakServer.handler(mode));
        ByteBuf request = Unpooled.copiedBuffer(new byte[10]);
        channel.writeInbound(request);
        int refCnt = request.refCnt();
        channel.finishAndReleaseAll();
        return refCnt;
    }
}
