package com.example.netty.ch05;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandler;
import io.netty.channel.embedded.EmbeddedChannel;
import io.netty.handler.codec.LengthFieldBasedFrameDecoder;
import java.nio.charset.StandardCharsets;

// "0005HELLO" 를 이진 길이로 읽은 결과와 ASCII 숫자로 읽은 결과를 비교한다.
public class AsciiHeaderDemo {

    static void decode(String title, ChannelHandler decoder) {
        EmbeddedChannel channel = new EmbeddedChannel(decoder);
        try {
            channel.writeInbound(Unpooled.copiedBuffer("0005HELLO", StandardCharsets.US_ASCII));
            ByteBuf frame = channel.readInbound();
            System.out.println(title + " [" + frame.toString(StandardCharsets.US_ASCII) + "]");
            frame.release();
        } catch (Exception e) {
            System.out.println(title + " " + e);
        }
    }

    public static void main(String[] args) {
        decode("이진 길이로 읽음 ", new LengthFieldBasedFrameDecoder(9999, 0, 4, 0, 4));
        decode("ASCII 숫자로 읽음", new AsciiLengthFrameDecoder(9999, 4));
    }
}
