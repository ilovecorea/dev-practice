package com.example.camel.ch05;

import java.io.DataInputStream;
import java.io.IOException;
import java.net.Socket;

import io.netty.handler.codec.LengthFieldBasedFrameDecoder;
import org.apache.camel.CamelContext;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.impl.DefaultCamelContext;

/** 디코더 인스턴스 하나를 그대로 등록하면 두 번째 연결부터 실패한다. */
public class SharedDecoder {

    public static void main(String[] args) throws Exception {
        CamelContext context = new DefaultCamelContext();
        Codecs.bind(context);
        // 잘못된 등록: 팩토리가 아니라 디코더 인스턴스를 등록했다.
        context.getRegistry().bind("badDec", new LengthFieldBasedFrameDecoder(4096, 0, 4, 0, 4));
        context.addRoutes(new RouteBuilder() {
            @Override
            public void configure() {
                from("netty:tcp://127.0.0.1:9151?encoders=#lenEnc,#strEnc&decoders=#badDec,#strDec")
                    .setBody(simple("ok:${body}"));
            }
        });
        context.start();

        for (int i = 1; i <= 2; i++) {
            try (Socket socket = new Socket("127.0.0.1", 9151)) {
                socket.getOutputStream().write(new byte[] {0, 0, 0, 2, 'h', 'i'});
                socket.setSoTimeout(2000);
                DataInputStream in = new DataInputStream(socket.getInputStream());
                byte[] reply = new byte[in.readInt()];
                in.readFully(reply);
                System.out.println("[연결 " + i + "] 응답=" + new String(reply, Codecs.CHARSET));
            } catch (IOException e) {
                System.out.println("[연결 " + i + "] 실패=" + e);
            }
        }
        context.stop();
    }
}
