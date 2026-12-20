package com.example.netty.ch05;

import io.netty.buffer.ByteBuf;
import io.netty.handler.codec.CorruptedFrameException;
import io.netty.handler.codec.LengthFieldBasedFrameDecoder;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;

// 길이 헤더가 "0047" 처럼 ASCII 숫자인 전문을 자른다. 길이 값에는 헤더가 포함되지 않는다.
public class AsciiLengthFrameDecoder extends LengthFieldBasedFrameDecoder {

    public AsciiLengthFrameDecoder(int maxFrameLength, int digits) {
        super(maxFrameLength, 0, digits, 0, digits);   // 헤더를 떼고 본문만 넘긴다.
    }

    // 길이 필드를 숫자로 바꾸는 부분만 다시 만든다. 자르고 기다리는 일은 부모가 한다.
    @Override
    protected long getUnadjustedFrameLength(ByteBuf buf, int offset, int length, ByteOrder order) {
        String text = buf.toString(offset, length, StandardCharsets.US_ASCII);
        for (int i = 0; i < length; i++) {
            if (text.charAt(i) < '0' || text.charAt(i) > '9') {
                buf.skipBytes(buf.readableBytes());   // 남겨 두면 같은 예외가 반복된다.
                throw new CorruptedFrameException("길이 헤더가 숫자가 아님: [" + text + "]");
            }
        }
        return Long.parseLong(text);
    }
}
