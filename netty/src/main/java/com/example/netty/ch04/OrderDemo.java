package com.example.netty.ch04;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.channel.ChannelOutboundHandlerAdapter;
import io.netty.channel.ChannelPromise;
import io.netty.channel.embedded.EmbeddedChannel;

// 인바운드와 아웃바운드 핸들러가 실행되는 순서를 출력한다.
public class OrderDemo {

    // 이름을 출력하고 다음 인바운드 핸들러로 넘긴다.
    static class In extends ChannelInboundHandlerAdapter {
        @Override
        public void channelRead(ChannelHandlerContext ctx, Object msg) {
            System.out.println("  받기   " + ctx.name());
            ctx.fireChannelRead(msg);
        }
    }

    // 이름을 출력하고 다음 아웃바운드 핸들러로 넘긴다.
    static class Out extends ChannelOutboundHandlerAdapter {
        @Override
        public void write(ChannelHandlerContext ctx, Object msg, ChannelPromise promise) {
            System.out.println("  보내기 " + ctx.name());
            ctx.write(msg, promise);
        }
    }

    // 요청을 받아 응답을 보낸다. 보내는 방법을 생성자로 고른다.
    static class Reply extends ChannelInboundHandlerAdapter {
        private final boolean fromTail;

        Reply(boolean fromTail) {
            this.fromTail = fromTail;
        }

        @Override
        public void channelRead(ChannelHandlerContext ctx, Object msg) {
            System.out.println("  업무   " + ctx.name());
            if (fromTail) {
                ctx.channel().writeAndFlush("응답");   // 파이프라인의 끝에서 출발한다.
            } else {
                ctx.writeAndFlush("응답");             // 이 핸들러의 바로 앞에서 출발한다.
            }
        }
    }

    static void run(String title, boolean fromTail) {
        System.out.println(title);
        EmbeddedChannel channel = new EmbeddedChannel();   // 소켓 없이 파이프라인만 실행한다.
        channel.pipeline()
                .addLast("in-1", new In())
                .addLast("out-1", new Out())
                .addLast("in-2", new In())
                .addLast("reply", new Reply(fromTail))
                .addLast("out-2", new Out());              // 업무 핸들러보다 뒤에 있다.
        channel.writeInbound("요청");
        System.out.println("  소켓으로 나간 값: " + channel.readOutbound());
        channel.finishAndReleaseAll();
    }

    public static void main(String[] args) {
        run("[ctx.writeAndFlush]", false);
        run("[channel.writeAndFlush]", true);
    }
}
