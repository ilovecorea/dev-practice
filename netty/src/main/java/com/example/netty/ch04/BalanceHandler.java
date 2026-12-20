package com.example.netty.ch04;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import java.util.HashMap;
import java.util.Map;

// 업무 처리: "BAL 계좌번호" 한 줄을 받아 잔액을 응답한다. 예외는 잡지 않는다.
public class BalanceHandler extends SimpleChannelInboundHandler<String> {

    private static final Map<String, Long> BALANCES = new HashMap<>();

    static {
        BALANCES.put("110-001", 50000L);
        BALANCES.put("110-002", 120000L);
    }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, String line) {
        String[] parts = line.trim().split(" ");
        if (parts.length != 2 || !"BAL".equals(parts[0])) {
            throw new IllegalArgumentException("요청 형식이 다름: " + line);
        }
        Long balance = BALANCES.get(parts[1]);
        if (balance == null) {
            throw new IllegalArgumentException("없는 계좌: " + parts[1]);
        }
        ctx.writeAndFlush("OK " + balance + "\n");
    }
}
