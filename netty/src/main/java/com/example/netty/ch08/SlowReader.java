package com.example.netty.ch08;

import java.io.InputStream;
import java.net.Socket;

// SlowReader <포트> <기다릴 시간(초)>: 접속한 뒤 한동안 읽지 않다가 끝까지 읽는다.
public class SlowReader {
    public static void main(String[] args) throws Exception {
        try (Socket s = new Socket("localhost", Integer.parseInt(args[0]))) {
            Thread.sleep(Integer.parseInt(args[1]) * 1000L);
            s.setSoTimeout(3000);
            InputStream in = s.getInputStream();
            byte[] buf = new byte[64 * 1024];
            long total = 0;
            for (int n = in.read(buf); n > 0; n = in.read(buf)) {
                total += n;
            }
            System.out.println("받은 크기: " + (total >> 10) + "KB");
        }
    }
}
