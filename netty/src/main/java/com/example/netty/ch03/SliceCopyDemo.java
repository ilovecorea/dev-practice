package com.example.netty.ch03;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import java.nio.charset.StandardCharsets;

// slice 는 원본과 메모리를 함께 쓰고, copy 는 새 메모리에 복사한다.
public class SliceCopyDemo {

    public static void main(String[] args) {
        ByteBuf origin = Unpooled.copiedBuffer("0011BODY", StandardCharsets.UTF_8);
        ByteBuf slice = origin.slice(4, 4);
        ByteBuf copy = origin.copy(4, 4);

        origin.setByte(4, 'b');   // 원본의 B 를 b 로 바꾼다.
        System.out.println("원본  " + text(origin));
        System.out.println("slice " + text(slice) + "  원본과 함께 바뀐다");
        System.out.println("copy  " + text(copy) + "  바뀌지 않는다");
        System.out.println("copy 의 바이트 " + ByteBufUtil.hexDump(copy));

        System.out.println("refCnt 원본=" + origin.refCnt()
                + " slice=" + slice.refCnt() + " copy=" + copy.refCnt());
        origin.release();         // 원본을 해제하면 slice 도 쓸 수 없다.
        System.out.println("원본 해제 뒤 slice=" + slice.refCnt() + " copy=" + copy.refCnt());
        try {
            slice.getByte(0);
        } catch (RuntimeException e) {
            System.out.println("slice 읽기 " + e);
        }
        System.out.println("copy 읽기 " + text(copy));
        copy.release();           // copy 는 따로 해제한다.
    }

    static String text(ByteBuf buf) {
        return buf.toString(StandardCharsets.UTF_8);
    }
}
