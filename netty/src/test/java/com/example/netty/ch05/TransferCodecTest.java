package com.example.netty.ch05;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.embedded.EmbeddedChannel;
import io.netty.handler.codec.CorruptedFrameException;
import io.netty.handler.codec.EncoderException;
import io.netty.handler.codec.TooLongFrameException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class TransferCodecTest {

    private static EmbeddedChannel codec() {
        return new EmbeddedChannel(new AsciiLengthFrameDecoder(1024, 4),
                new AsciiLengthPrepender(), new TransferCodec());
    }

    // 전문을 1바이트씩 넣어도 마지막 바이트가 들어온 뒤에 객체가 하나 나온다.
    @Test
    void 한_바이트씩_도착해도_전문을_만든다() {
        EmbeddedChannel channel = codec();
        byte[] bytes = RawClient.transfer(1, 10000, "김하나");
        for (byte b : bytes) {
            assertNull(channel.readInbound());
            channel.writeInbound(Unpooled.wrappedBuffer(new byte[] {b}));
        }
        assertEquals("0200/1/110-001/10000/김하나", channel.readInbound().toString());
        assertFalse(channel.finish());
    }

    @Test
    void 객체를_보내면_받을_때와_같은_바이트가_된다() {
        EmbeddedChannel channel = codec();
        channel.writeOutbound(new Transfer("0200", 1, "110-001", 10000, "김하나"));
        ByteBuf header = channel.readOutbound();
        ByteBuf body = channel.readOutbound();
        ByteBuf all = Unpooled.wrappedBuffer(header, body);
        assertEquals(new String(RawClient.transfer(1, 10000, "김하나"), Charset.forName("EUC-KR")),
                all.toString(Charset.forName("EUC-KR")));
        all.release();
    }

    @Test
    void 잘못된_전문은_예외가_발생한다() {
        assertThrows(TooLongFrameException.class, () -> codec().writeInbound(ascii("9999")));
        assertThrows(CorruptedFrameException.class, () -> codec().writeInbound(ascii("00A7")));
        // 한글 여섯 글자는 12바이트라서 10바이트 필드에 들어가지 않는다.
        assertThrows(EncoderException.class, () -> codec().writeOutbound(
                new Transfer("0200", 1, "110-001", 1, "남궁하나두리")));
    }

    private static ByteBuf ascii(String text) {
        return Unpooled.copiedBuffer(text, StandardCharsets.US_ASCII);
    }
}
