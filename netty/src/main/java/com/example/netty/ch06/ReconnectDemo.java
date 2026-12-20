package com.example.netty.ch06;

import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.util.concurrent.Future;

// 서버를 늦게 띄우고, 중간에 내렸다가 다시 띄우며 재연결을 확인한다. 약 10초 뒤에 끝난다.
public class ReconnectDemo {

    static void call(ReconnectClient client, int no, int delay) throws InterruptedException {
        Future<String> f = client.send(Frames.request(no, delay), 3000).await();
        System.out.println("요청 " + no + " -> " + (f.isSuccess() ? f.getNow() : f.cause()));
    }

    public static void main(String[] args) throws Exception {
        NioEventLoopGroup group = new NioEventLoopGroup(1);
        ReconnectClient client = new ReconnectClient(group, "localhost", 9061);
        MockServer server = new MockServer();

        client.connect();              // 서버가 없다.
        Thread.sleep(2000);
        call(client, 1, 100);
        server.start(9061);
        System.out.println("--- 서버 시작");
        Thread.sleep(2500);
        call(client, 2, 100);

        new Thread(() -> {             // 1초 뒤, 3번 요청이 응답을 기다릴 때 서버를 내린다.
            try {
                Thread.sleep(1000);
                System.out.println("--- 서버 중지");
                server.stop();
                server.start(9061);
                System.out.println("--- 서버 다시 시작");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }).start();
        call(client, 3, 2500);
        Thread.sleep(1500);
        call(client, 4, 100);

        client.close();
        server.shutdown();
        group.shutdownGracefully();
    }
}
