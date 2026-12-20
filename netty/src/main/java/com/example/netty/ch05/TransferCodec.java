package com.example.netty.ch05;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.CorruptedFrameException;
import io.netty.handler.codec.EncoderException;
import io.netty.handler.codec.MessageToMessageCodec;
import java.nio.charset.Charset;
import java.util.List;

// 전문 본문(47바이트)과 Transfer 객체를 서로 바꾼다.
public class TransferCodec extends MessageToMessageCodec<ByteBuf, Transfer> {

    private static final Charset EUC_KR = Charset.forName("EUC-KR");
    private static final int BODY_LENGTH = 47;

    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf body, List<Object> out) {
        if (body.readableBytes() != BODY_LENGTH) {
            throw new CorruptedFrameException("본문 길이가 다름: " + body.readableBytes());
        }
        // 생성자의 인자는 왼쪽부터 계산되므로 전문의 필드 순서대로 읽는다.
        out.add(new Transfer(text(body, 4), number(body, 10), text(body, 10),
                number(body, 13), text(body, 10)));
    }

    @Override
    protected void encode(ChannelHandlerContext ctx, Transfer t, List<Object> out) {
        ByteBuf body = ctx.alloc().buffer(BODY_LENGTH);
        try {
            writeText(body, t.type, 4);
            writeText(body, String.format("%010d", t.no), 10);      // 숫자는 왼쪽을 0으로
            writeText(body, t.account, 10);
            writeText(body, String.format("%013d", t.amount), 13);
            writeText(body, t.name, 10);                            // 문자는 오른쪽을 공백으로
            out.add(body.retain());
        } finally {
            body.release();   // 중간에 예외가 발생해도 버퍼를 돌려준다.
        }
    }

    // 글자 수가 아니라 바이트 수만큼 읽은 뒤 문자열로 바꾼다.
    private static String text(ByteBuf body, int bytes) {
        return body.readCharSequence(bytes, EUC_KR).toString().trim();
    }

    private static long number(ByteBuf body, int bytes) {
        return Long.parseLong(text(body, bytes));
    }

    private static void writeText(ByteBuf body, String value, int bytes) {
        byte[] encoded = value.getBytes(EUC_KR);
        if (encoded.length > bytes) {
            throw new EncoderException(bytes + "바이트 필드를 넘음: " + value);
        }
        body.writeBytes(encoded);
        for (int i = encoded.length; i < bytes; i++) {
            body.writeByte(' ');
        }
    }
}
