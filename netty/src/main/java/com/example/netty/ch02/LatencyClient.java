package com.example.netty.ch02;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

// 연결 4개를 맺고, 연결 1만 SLOW 를 보낸 뒤 나머지 연결의 응답 시간을 측정한다.
public class LatencyClient {

    public static void main(String[] args) throws Exception {
        Socket[] sockets = new Socket[4];
        for (int i = 0; i < sockets.length; i++) {
            sockets[i] = new Socket("localhost", 9020);
        }
        Thread[] threads = new Thread[4];
        for (int i = 0; i < sockets.length; i++) {
            String request = (i == 0 ? "SLOW-" : "FAST-") + (i + 1);
            Socket socket = sockets[i];
            threads[i] = new Thread(() -> call(socket, request));
            threads[i].start();
            Thread.sleep(100);   // SLOW 가 먼저 도착하게 간격을 둔다.
        }
        for (Thread thread : threads) {
            thread.join();
        }
    }

    static void call(Socket socket, String request) {
        try (Socket s = socket) {
            BufferedReader in = new BufferedReader(
                    new InputStreamReader(s.getInputStream(), StandardCharsets.UTF_8));
            long start = System.nanoTime();
            s.getOutputStream().write((request + "\n").getBytes(StandardCharsets.UTF_8));
            String reply = in.readLine();
            System.out.printf("%-10s %5d ms%n", reply, (System.nanoTime() - start) / 1_000_000);
        } catch (IOException e) {
            System.out.println(request + " 오류 " + e);
        }
    }
}
