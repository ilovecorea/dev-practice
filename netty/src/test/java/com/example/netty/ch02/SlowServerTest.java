package com.example.netty.ch02;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import io.netty.channel.embedded.EmbeddedChannel;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;

class SlowServerTest {

    @Test
    void 예약한_응답은_3초가_지난_뒤에_나간다() {
        EmbeddedChannel channel = new EmbeddedChannel(new SlowServer.ScheduleHandler());
        channel.freezeTime();                        // 테스트가 시간을 직접 넘긴다.
        channel.writeInbound("SLOW-1", "FAST-2");

        assertEquals("FAST-2 OK\n", channel.readOutbound());
        channel.advanceTimeBy(2, TimeUnit.SECONDS);
        channel.runScheduledPendingTasks();
        assertNull(channel.readOutbound());
        channel.advanceTimeBy(1, TimeUnit.SECONDS);
        channel.runScheduledPendingTasks();
        assertEquals("SLOW-1 OK\n", channel.readOutbound());
        channel.finish();
    }
}
