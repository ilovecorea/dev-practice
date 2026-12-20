package com.example.netty.ch03;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.nio.charset.StandardCharsets;

// 쓰고 읽을 때 readerIndex 와 writerIndex 가 어떻게 바뀌는지 출력한다.
public class IndexDemo {

    public static void main(String[] args) {
        ByteBuf buf = Unpooled.buffer(16);   // 처음 용량은 16바이트
        print("만든 직후", buf);

        buf.writeInt(1500);                                     // 4바이트
        buf.writeBytes("KRW".getBytes(StandardCharsets.UTF_8)); // 3바이트
        print("7바이트 쓰기", buf);

        System.out.println("getInt(0)    = " + buf.getInt(0));  // 인덱스가 바뀌지 않는다.
        print("getInt 뒤", buf);

        System.out.println("readInt()    = " + buf.readInt());  // 읽은 만큼 readerIndex 가 늘어난다.
        print("readInt 뒤", buf);

        buf.writeBytes(new byte[20]);                           // 용량을 넘으면 늘어난다.
        print("20바이트 쓰기", buf);

        buf.readerIndex(0);                                     // 처음부터 다시 읽는다.
        print("readerIndex(0)", buf);

        buf.skipBytes(buf.readableBytes());                     // 남은 데이터를 건너뛴다.
        print("모두 건너뛰기", buf);
        try {
            buf.readByte();                                     // 읽을 데이터가 없다.
        } catch (IndexOutOfBoundsException e) {
            System.out.println(e);
        }
        buf.release();
    }

    static void print(String step, ByteBuf buf) {
        System.out.println("[" + step + "] reader=" + buf.readerIndex()
                + " writer=" + buf.writerIndex()
                + " 읽을 수 있음=" + buf.readableBytes()
                + " 용량=" + buf.capacity());
    }
}
