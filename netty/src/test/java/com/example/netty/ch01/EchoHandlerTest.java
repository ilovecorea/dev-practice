package com.example.netty.ch01;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.embedded.EmbeddedChannel;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class EchoHandlerTest {

    @Test
    void 받은_데이터를_그대로_돌려준다() {
        EmbeddedChannel channel = new EmbeddedChannel(new EchoHandler());
        ByteBuf request = Unpooled.copiedBuffer("hello", StandardCharsets.UTF_8);

        channel.writeInbound(request);

        ByteBuf reply = channel.readOutbound();
        assertEquals("hello", reply.toString(StandardCharsets.UTF_8));
        reply.release();
        assertFalse(channel.finish());
    }
}
