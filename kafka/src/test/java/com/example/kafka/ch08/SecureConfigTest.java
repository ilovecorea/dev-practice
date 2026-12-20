package com.example.kafka.ch08;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Paths;
import java.util.Properties;
import java.util.concurrent.ExecutionException;
import org.apache.kafka.common.errors.GroupAuthorizationException;
import org.apache.kafka.common.errors.SaslAuthenticationException;
import org.apache.kafka.common.errors.SslAuthenticationException;
import org.junit.jupiter.api.Test;

class SecureConfigTest {

    @Test
    void TLS와_SASL을_함께_쓰는_설정을_만든다() {
        Properties p = SecureConfig.client("order", "pw", Paths.get("t.p12"), "store");
        assertEquals("SASL_SSL", p.get("security.protocol"));
        assertEquals("SCRAM-SHA-256", p.get("sasl.mechanism"));
        assertEquals("t.p12", p.get("ssl.truststore.location"));
        assertTrue(p.get("sasl.jaas.config").toString().endsWith("password=\"pw\";"));
    }

    @Test
    void 비밀번호의_큰따옴표를_이스케이프한다() {
        assertTrue(SecureConfig.jaas("u", "a\"b").contains("password=\"a\\\"b\""));
    }

    @Test
    void 예외의_원인으로_실패한_단계를_정한다() {
        assertTrue(ErrorKind.of(new ExecutionException(
                new SaslAuthenticationException("x"))).startsWith("SASL"));
        assertTrue(ErrorKind.of(new SslAuthenticationException("x")).startsWith("TLS"));
        assertTrue(ErrorKind.of(new GroupAuthorizationException("g")).contains("그룹"));
        assertEquals("그 밖의 오류", ErrorKind.of(new IllegalStateException("x")));
    }
}
