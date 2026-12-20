package com.example.netty.ch05;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.EncoderException;
import io.netty.handler.codec.MessageToMessageEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

// 본문 앞에 ASCII 숫자 4자리 길이를 붙인다. 필드가 없으므로 여러 연결이 함께 써도 된다.
@ChannelHandler.Sharable
public class AsciiLengthPrepender extends MessageToMessageEncoder<ByteBuf> {

    @Override
    protected void encode(ChannelHandlerContext ctx, ByteBuf body, List<Object> out) {
        int length = body.readableBytes();
        if (length > 9999) {
            throw new EncoderException("길이가 4자리를 넘음: " + length);
        }
        ByteBuf header = ctx.alloc().buffer(4);
        header.writeCharSequence(String.format("%04d", length), StandardCharsets.US_ASCII);
        out.add(header);
        out.add(body.retain());   // 부모 클래스가 body 를 해제하므로 참조 카운트를 하나 늘린다.
    }
}
