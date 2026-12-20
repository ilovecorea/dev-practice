package com.example.netty.ch08;

import io.netty.buffer.PooledByteBufAllocator;
import io.netty.channel.ChannelOption;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.util.internal.PlatformDependent;

// 아무것도 설정하지 않았을 때 Netty가 쓰는 값을 출력한다.
public class ShowDefaults {
    public static void main(String[] args) throws Exception {
        NioServerSocketChannel server = new NioServerSocketChannel();
        NioSocketChannel socket = new NioSocketChannel();
        NioEventLoopGroup group = new NioEventLoopGroup();

        print("CPU 수", Runtime.getRuntime().availableProcessors());
        print("이벤트 루프 수", group.executorCount());
        print("SO_BACKLOG", server.config().getOption(ChannelOption.SO_BACKLOG));
        print("TCP_NODELAY", socket.config().getOption(ChannelOption.TCP_NODELAY));
        print("SO_KEEPALIVE", socket.config().getOption(ChannelOption.SO_KEEPALIVE));
        print("CONNECT_TIMEOUT_MILLIS",
            socket.config().getOption(ChannelOption.CONNECT_TIMEOUT_MILLIS));
        print("WRITE_BUFFER_WATER_MARK",
            socket.config().getOption(ChannelOption.WRITE_BUFFER_WATER_MARK));
        print("다이렉트 메모리 한도(MB)", PlatformDependent.maxDirectMemory() / 1024 / 1024);
        print("다이렉트 아레나 수", PooledByteBufAllocator.defaultNumDirectArena());
        // 이벤트 루프 스레드는 첫 작업을 받을 때 시작하므로, 여기서는 종료할 스레드가 없다.
    }

    private static void print(String name, Object value) {
        System.out.println(name + " = " + value);
    }
}
