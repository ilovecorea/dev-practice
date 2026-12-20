package com.example.netty.ch01;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.util.concurrent.DefaultThreadFactory;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

// 연결 수를 늘리며 두 서버의 스레드 수를 센다.
public class ThreadCountDemo {

    public static void main(String[] args) throws Exception {
        // 1. Java 소켓 서버
        ServerSocket socketServer = new ServerSocket(0);   // 0이면 빈 포트를 쓴다.
        Thread acceptor = new Thread(() -> {
            try {
                SocketEchoServer.acceptLoop(socketServer);
            } catch (IOException e) {
                // 서버 소켓을 닫으면 accept 가 끝난다.
            }
        }, "socket-echo-accept");
        acceptor.setDaemon(true);
        acceptor.start();

        // 2. Netty 서버. 스레드 이름으로 세려고 이름을 지정한다.
        EventLoopGroup boss = new NioEventLoopGroup(1, new DefaultThreadFactory("netty-boss"));
        EventLoopGroup worker = new NioEventLoopGroup(4, new DefaultThreadFactory("netty-worker"));
        int nettyPort = ((InetSocketAddress) new ServerBootstrap().group(boss, worker)
                .channel(NioServerSocketChannel.class)
                .childHandler(new ChannelInitializer<SocketChannel>() {
                    @Override
                    protected void initChannel(SocketChannel ch) {
                        ch.pipeline().addLast(new ChannelInboundHandlerAdapter() {
                            @Override
                            public void channelRead(ChannelHandlerContext ctx, Object msg) {
                                ctx.writeAndFlush(msg);
                            }
                        });
                    }
                })
                .bind(0).sync().channel().localAddress()).getPort();

        System.out.println("연결 수 | Java 소켓 | Netty");
        for (int count : new int[] {1, 10, 100, 500, 1000}) {
            int socket = countThreads(socketServer.getLocalPort(), count, "socket-echo-");
            int netty = countThreads(nettyPort, count, "netty-");
            System.out.printf("%7d | %9d | %5d%n", count, socket, netty);
        }
        socketServer.close();
        worker.shutdownGracefully();
        boss.shutdownGracefully();
    }

    // count 개를 연결해 한 번씩 주고받은 뒤, 이름이 prefix 로 시작하는 스레드를 센다.
    static int countThreads(int port, int count, String prefix) throws Exception {
        List<Socket> sockets = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            Socket socket = new Socket("localhost", port);
            sockets.add(socket);
            socket.getOutputStream().write('A');
            if (socket.getInputStream().read() != 'A') {
                throw new IllegalStateException("응답이 다르다");
            }
        }
        long threads = Thread.getAllStackTraces().keySet().stream()
                .filter(t -> t.getName().startsWith(prefix)).count();
        for (Socket socket : sockets) {
            socket.close();
        }
        Thread.sleep(300);   // 소켓 서버의 스레드가 끝날 시간을 준다.
        return (int) threads;
    }
}
