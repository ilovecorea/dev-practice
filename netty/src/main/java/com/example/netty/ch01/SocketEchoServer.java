package com.example.netty.ch01;

import java.io.IOException;
import java.io.InputStream;
import java.net.ServerSocket;
import java.net.Socket;

// Java 소켓으로 만든 에코 서버. 연결마다 스레드를 하나씩 만든다.
public class SocketEchoServer {

    public static void main(String[] args) throws IOException {
        ServerSocket server = new ServerSocket(9002);
        System.out.println("소켓 에코 서버 시작 " + server.getLocalPort());
        acceptLoop(server);
    }

    static void acceptLoop(ServerSocket server) throws IOException {
        int seq = 0;
        while (!server.isClosed()) {
            Socket socket = server.accept();   // 연결이 올 때까지 이 스레드가 멈춘다.
            Thread thread = new Thread(() -> echo(socket), "socket-echo-" + ++seq);
            thread.setDaemon(true);
            thread.start();
        }
    }

    static void echo(Socket socket) {
        try (Socket s = socket; InputStream in = s.getInputStream()) {
            byte[] buf = new byte[1024];
            int n;
            while ((n = in.read(buf)) != -1) {   // 데이터가 올 때까지 이 스레드가 멈춘다.
                s.getOutputStream().write(buf, 0, n);
            }
        } catch (IOException e) {
            System.out.println("연결 오류 " + e.getMessage());
        }
    }
}
