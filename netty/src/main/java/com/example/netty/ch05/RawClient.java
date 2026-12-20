package com.example.netty.ch05;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.nio.charset.Charset;

// 전문을 보내는 클라이언트. 인자: 포트, normal(기본) 또는 too-long 또는 bad-header
public class RawClient {

    static final Charset EUC_KR = Charset.forName("EUC-KR");

    // 길이(4) + 종별(4) + 거래 고유번호(10) + 계좌번호(10) + 금액(13) + 받는 분(10)
    // 길이 값에는 헤더 4바이트를 넣지 않으므로 47 이다.
    static byte[] transfer(int no, int amount, String name) {
        String body = String.format("0200%010d%-10s%013d%s", no, "110-001", amount, name);
        StringBuilder padded = new StringBuilder(body);
        while (padded.toString().getBytes(EUC_KR).length < 47) {
            padded.append(' ');        // 글자 수가 아니라 바이트 수로 채운다.
        }
        return ("0047" + padded).getBytes(EUC_KR);
    }

    public static void main(String[] args) throws Exception {
        int port = Integer.parseInt(args[0]);
        String mode = args.length > 1 ? args[1] : "normal";
        try (Socket socket = new Socket("localhost", port)) {
            socket.setTcpNoDelay(true);
            socket.setSoTimeout(1000);
            OutputStream out = socket.getOutputStream();
            if ("too-long".equals(mode)) {
                out.write("9999".getBytes(EUC_KR));       // 최대 길이보다 큰 길이 값
            } else if ("bad-header".equals(mode)) {
                out.write("00A7".getBytes(EUC_KR));       // 숫자가 아닌 길이 값
            } else {
                for (int i = 1; i <= 3; i++) {            // 전문 세 건을 쉬지 않고 보낸다.
                    out.write(transfer(i, i * 10000, "김하나"));
                }
                Thread.sleep(300);
                byte[] fourth = transfer(4, 40000, "이두리");
                out.write(fourth, 0, 20);                 // 한 건을 둘로 나눠 보낸다.
                Thread.sleep(300);
                out.write(fourth, 20, fourth.length - 20);
            }
            InputStream in = socket.getInputStream();
            byte[] buf = new byte[1024];
            try {
                for (int n = in.read(buf); n >= 0; n = in.read(buf)) {
                    System.out.println("받음 [" + new String(buf, 0, n, EUC_KR) + "]");
                }
                System.out.println("서버가 연결을 닫음");
            } catch (SocketTimeoutException e) {
                System.out.println("1초 동안 더 받은 데이터 없음");
            }
        }
    }
}
