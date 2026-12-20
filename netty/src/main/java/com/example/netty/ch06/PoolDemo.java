package com.example.netty.ch06;

import io.netty.bootstrap.Bootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelOption;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.pool.AbstractChannelPoolHandler;
import io.netty.channel.pool.ChannelHealthChecker;
import io.netty.channel.pool.FixedChannelPool;
import io.netty.channel.pool.FixedChannelPool.AcquireTimeoutAction;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.util.concurrent.Future;
import java.util.concurrent.CountDownLatch;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// 연결 두 개를 요청 다섯 건이 나눠 쓴다. 인자로 leak 을 주면 연결을 돌려주지 않는다.
public class PoolDemo {

    private static final Logger log = LoggerFactory.getLogger(PoolDemo.class);

    static FixedChannelPool newPool(NioEventLoopGroup group) {
        Bootstrap bootstrap = new Bootstrap()
                .group(group)
                .channel(NioSocketChannel.class)
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, 2000)
                .remoteAddress("localhost", 9060);
        return new FixedChannelPool(bootstrap,
                new AbstractChannelPoolHandler() {
                    @Override
                    public void channelCreated(Channel ch) {     // 새 연결을 만들 때만 실행된다.
                        log.info("새 연결 {}", ch.id());
                        Frames.add(ch.pipeline());
                        ch.pipeline().addLast(new PendingHandler());
                    }
                },
                ChannelHealthChecker.ACTIVE,   // 꺼낼 때 끊긴 연결은 버린다.
                AcquireTimeoutAction.FAIL,     // 시간 안에 못 얻으면 실패로 끝낸다.
                500,                           // 연결을 얻을 때까지 기다리는 시간(ms)
                2,                             // 최대 연결 수
                2);                            // 연결을 기다릴 수 있는 요청 수
    }

    // 연결을 얻어 요청을 보내고, 결과와 상관없이 연결을 돌려준다.
    static void call(FixedChannelPool pool, int no, boolean leak, CountDownLatch latch) {
        pool.acquire().addListener((Future<Channel> acquired) -> {
            if (!acquired.isSuccess()) {
                log.warn("요청 {} 연결을 얻지 못함: {}", no, acquired.cause().toString());
                latch.countDown();
                return;
            }
            Channel ch = acquired.getNow();
            ch.pipeline().get(PendingHandler.class)
                    .send(Frames.request(no, 300), 1000)
                    .addListener(f -> {
                        log.info("요청 {} 연결 {} -> {}", no, ch.id(),
                                f.isSuccess() ? f.getNow() : f.cause());
                        if (!leak) {
                            pool.release(ch);          // 성공하든 실패하든 돌려준다.
                        }
                        latch.countDown();
                    });
        });
    }

    public static void main(String[] args) throws Exception {
        boolean leak = args.length > 0 && "leak".equals(args[0]);
        NioEventLoopGroup group = new NioEventLoopGroup(2);
        FixedChannelPool pool = newPool(group);
        CountDownLatch latch = new CountDownLatch(5);
        for (int no = 1; no <= 5; no++) {
            call(pool, no, leak, latch);
        }
        latch.await();
        log.info("사용 중인 연결 {}", pool.acquiredChannelCount());
        pool.close();
        group.shutdownGracefully();
    }
}
