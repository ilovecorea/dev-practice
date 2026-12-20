package com.example.netty.ch03;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.PooledByteBufAllocator;
import io.netty.util.IllegalReferenceCountException;

// 참조 카운트가 0이 되면 버퍼가 풀로 돌아가고, 그 뒤에는 쓸 수 없다.
public class RefCntDemo {

    public static void main(String[] args) {
        ByteBuf buf = PooledByteBufAllocator.DEFAULT.directBuffer(16);
        System.out.println("만든 직후 " + buf.refCnt());

        buf.retain();
        System.out.println("retain    " + buf.refCnt());

        System.out.println("release   " + buf.release() + " " + buf.refCnt());   // 아직 남아 있다.
        System.out.println("release   " + buf.release() + " " + buf.refCnt());   // 0이 되어 해제된다.

        try {
            buf.writeInt(1);   // 해제한 버퍼에 쓴다.
        } catch (IllegalReferenceCountException e) {
            System.out.println("쓰기      " + e);
        }
        try {
            buf.release();     // 한 번 더 해제한다.
        } catch (IllegalReferenceCountException e) {
            System.out.println("중복 해제 " + e);
        }
    }
}
