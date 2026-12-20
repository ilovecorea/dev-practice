package com.example.netty.ch03;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufAllocator;
import io.netty.buffer.PooledByteBufAllocator;

// heap 버퍼와 direct 버퍼를 비교한다.
public class HeapDirectDemo {

    public static void main(String[] args) {
        PooledByteBufAllocator alloc = PooledByteBufAllocator.DEFAULT;
        System.out.println("기본 할당자 " + ByteBufAllocator.DEFAULT.getClass().getSimpleName());

        ByteBuf heap = alloc.heapBuffer(1024);       // Java 힙의 byte[]
        ByteBuf direct = alloc.directBuffer(1024);   // 힙 밖의 메모리
        ByteBuf basic = alloc.buffer(1024);          // 종류를 정하지 않으면 direct
        System.out.println("heap   hasArray=" + heap.hasArray() + " isDirect=" + heap.isDirect());
        System.out.println("direct hasArray=" + direct.hasArray()
                + " isDirect=" + direct.isDirect());
        System.out.println("buffer isDirect=" + basic.isDirect());
        System.out.println("사용량 heap=" + alloc.metric().usedHeapMemory()
                + " direct=" + alloc.metric().usedDirectMemory());

        direct.writeInt(1500);
        try {
            direct.array();                          // direct 버퍼에는 byte[] 가 없다.
        } catch (UnsupportedOperationException e) {
            System.out.println("array() " + e);
        }
        byte[] bytes = new byte[direct.readableBytes()];
        direct.readBytes(bytes);                     // byte[] 가 필요하면 복사한다.
        System.out.println("복사한 바이트 수 " + bytes.length);

        heap.release();
        direct.release();
        basic.release();
    }
}
