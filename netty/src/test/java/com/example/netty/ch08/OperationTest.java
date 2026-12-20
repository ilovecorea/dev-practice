package com.example.netty.ch08;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.netty.channel.Channel;
import io.netty.channel.embedded.EmbeddedChannel;
import io.netty.handler.timeout.IdleStateEvent;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.InetSocketAddress;
import java.net.Socket;
import org.junit.jupiter.api.Test;

class OperationTest {

    @Test
    void 유휴_이벤트를_받으면_연결을_끊는다() {
        EmbeddedChannel ch = new EmbeddedChannel(new LineServer.LineHandler());
        assertTrue(ch.isOpen());
        ch.pipeline().fireUserEventTriggered(IdleStateEvent.READER_IDLE_STATE_EVENT);
        assertFalse(ch.isOpen());
    }

    @Test
    void 처리_중인_요청의_응답을_보낸_뒤_종료한다() throws Exception {
        GracefulServer server = new GracefulServer(500);
        Channel ch = server.start(0);
        int port = ((InetSocketAddress) ch.localAddress()).getPort();
        try (Socket socket = new Socket("localhost", port)) {
            socket.getOutputStream().write("job\n".getBytes("UTF-8"));
            Thread.sleep(200);      // 서버가 요청을 받을 때까지 기다린다
            server.stopOrdered(5);
            BufferedReader in = new BufferedReader(
                new InputStreamReader(socket.getInputStream(), "UTF-8"));
            assertEquals("OK job", in.readLine());
        }
    }
}
