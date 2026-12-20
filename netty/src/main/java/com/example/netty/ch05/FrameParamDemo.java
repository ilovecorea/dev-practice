package com.example.netty.ch05;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import io.netty.channel.embedded.EmbeddedChannel;
import io.netty.handler.codec.LengthFieldBasedFrameDecoder;
import io.netty.handler.codec.LengthFieldPrepender;
import java.nio.charset.StandardCharsets;

// LengthFieldBasedFrameDecoder 의 인자를 바꿔 가며 같은 본문 "HELLO"(48454c4c4f)를 꺼낸다.
public class FrameParamDemo {

    static void decode(String title, LengthFieldBasedFrameDecoder decoder, String hex) {
        System.out.println(title);
        System.out.println("  받은 바이트 " + hex);
        EmbeddedChannel channel = new EmbeddedChannel(decoder);
        try {
            channel.writeInbound(Unpooled.wrappedBuffer(ByteBufUtil.decodeHexDump(hex)));
            ByteBuf frame = channel.readInbound();
            System.out.println("  꺼낸 전문   "
                    + (frame == null ? "없음(더 기다림)" : ByteBufUtil.hexDump(frame)));
            if (frame != null) {
                frame.release();
            }
        } catch (Exception e) {
            System.out.println("  " + e);
        }
        channel.finishAndReleaseAll();
    }

    static void prepend(String title, LengthFieldPrepender prepender) {
        EmbeddedChannel channel = new EmbeddedChannel(prepender);
        channel.writeOutbound(Unpooled.copiedBuffer("HELLO", StandardCharsets.US_ASCII));
        StringBuilder hex = new StringBuilder();
        for (ByteBuf b = channel.readOutbound(); b != null; b = channel.readOutbound()) {
            hex.append(ByteBufUtil.hexDump(b));
            b.release();
        }
        System.out.println(title + " " + hex);
        channel.finishAndReleaseAll();
    }

    public static void main(String[] args) {
        // 인자 순서: 최대 길이, 길이 필드 위치, 길이 필드 크기, 길이 보정, 앞에서 버릴 바이트 수
        decode("1) 2바이트 길이(본문만), 헤더 남김",
                new LengthFieldBasedFrameDecoder(1024, 0, 2, 0, 0), "000548454c4c4f");
        decode("2) 2바이트 길이(본문만), 헤더 버림",
                new LengthFieldBasedFrameDecoder(1024, 0, 2, 0, 2), "000548454c4c4f");
        decode("3) 4바이트 길이(헤더 4바이트 포함)",
                new LengthFieldBasedFrameDecoder(1024, 0, 4, -4, 4), "0000000948454c4c4f");
        decode("4) 3)에서 보정을 빠뜨림",
                new LengthFieldBasedFrameDecoder(1024, 0, 4, 0, 4), "0000000948454c4c4f");
        decode("5) 앞에 2바이트 식별값(cafe), 뒤에 1바이트 종별(01). 길이는 본문만",
                new LengthFieldBasedFrameDecoder(1024, 2, 2, 1, 4), "cafe00050148454c4c4f");

        prepend("LengthFieldPrepender(2)      ", new LengthFieldPrepender(2));
        prepend("LengthFieldPrepender(4, true)", new LengthFieldPrepender(4, true));
    }
}
