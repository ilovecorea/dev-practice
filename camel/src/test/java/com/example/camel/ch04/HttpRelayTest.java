package com.example.camel.ch04;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.net.HttpURLConnection;
import java.net.ServerSocket;
import java.net.URL;

import org.apache.camel.CamelContext;
import org.apache.camel.impl.DefaultCamelContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class HttpRelayTest {

    private final CamelContext context = new DefaultCamelContext();
    private int port;

    @BeforeEach
    void start() throws Exception {
        port = freePort();
        int bankPort = freePort();
        context.addRoutes(new MockBank.BankRoutes(bankPort));
        context.addRoutes(new HttpRelay.RelayRoutes(port, "127.0.0.1:" + bankPort));
        context.start();
    }

    @AfterEach
    void stop() {
        context.stop();
    }

    @Test
    void 실패를_HTTP_상태로_바꾼다() throws Exception {
        assertEquals(200, status("/safe?account=110-001"));
        assertEquals(404, status("/safe?account=404"));
        assertEquals(502, status("/safe?account=500"));
        assertEquals(500, status("/naive?account=110-001"));
    }

    private int status(String path) throws Exception {
        URL url = new URL("http://127.0.0.1:" + port + path);
        return ((HttpURLConnection) url.openConnection()).getResponseCode();
    }

    private static int freePort() throws Exception {
        try (ServerSocket socket = new ServerSocket(0)) {
            return socket.getLocalPort();
        }
    }
}
