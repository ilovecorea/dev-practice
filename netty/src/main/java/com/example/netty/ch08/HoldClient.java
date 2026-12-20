package com.example.netty.ch08;

import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

// HoldClient <포트> <연결 수> <유지할 시간(초)>: 연결만 열어 두고 아무것도 보내지 않는다.
public class HoldClient {
    public static void main(String[] args) throws Exception {
        List<Socket> sockets = new ArrayList<>();
        for (int i = 0; i < Integer.parseInt(args[1]); i++) {
            sockets.add(new Socket("localhost", Integer.parseInt(args[0])));
        }
        System.out.println("연결 " + sockets.size() + "개를 열었다");
        Thread.sleep(Integer.parseInt(args[2]) * 1000L);
        for (Socket s : sockets) {
            s.close();
        }
    }
}
