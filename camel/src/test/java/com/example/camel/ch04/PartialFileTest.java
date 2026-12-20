package com.example.camel.ch04;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.nio.file.Files;
import java.nio.file.Path;

import org.apache.camel.CamelContext;
import org.apache.camel.ConsumerTemplate;
import org.apache.camel.impl.DefaultCamelContext;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PartialFileTest {

    @Test
    void 완료_파일이_생기기_전에는_읽지_않는다(@TempDir Path dir) throws Exception {
        Files.write(dir.resolve("t.txt"), "본문".getBytes("UTF-8"));
        try (CamelContext context = new DefaultCamelContext()) {
            context.start();
            ConsumerTemplate consumer = context.createConsumerTemplate();
            String uri = "file:" + dir + "?initialDelay=0&charset=UTF-8"
                    + PartialFile.option("done");
            assertNull(consumer.receiveBody(uri, 800, String.class));
            Files.createFile(dir.resolve("t.txt.done"));
            assertEquals("본문", consumer.receiveBody(uri, 3000, String.class));
        }
    }
}
