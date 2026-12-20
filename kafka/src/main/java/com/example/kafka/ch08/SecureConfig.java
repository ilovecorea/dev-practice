package com.example.kafka.ch08;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;
import org.apache.kafka.clients.CommonClientConfigs;
import org.apache.kafka.common.config.SaslConfigs;
import org.apache.kafka.common.config.SslConfigs;

// TLS 와 SASL/SCRAM 접속 설정을 만든다. 생산자, 소비자, AdminClient 가 함께 쓴다.
public final class SecureConfig {

    static final Path WORK = Paths.get("ch08/work");

    private SecureConfig() {
    }

    static Properties client(String user, String password, Path truststore,
                             String storePassword) {
        Properties p = new Properties();
        p.put(CommonClientConfigs.BOOTSTRAP_SERVERS_CONFIG, "localhost:39092");
        // TLS 로 암호화하고 SASL 로 인증한다
        p.put(CommonClientConfigs.SECURITY_PROTOCOL_CONFIG, "SASL_SSL");
        p.put(SslConfigs.SSL_TRUSTSTORE_LOCATION_CONFIG, truststore.toString());
        p.put(SslConfigs.SSL_TRUSTSTORE_TYPE_CONFIG, "PKCS12");
        p.put(SslConfigs.SSL_TRUSTSTORE_PASSWORD_CONFIG, storePassword);
        p.put(SaslConfigs.SASL_MECHANISM, "SCRAM-SHA-256");
        p.put(SaslConfigs.SASL_JAAS_CONFIG, jaas(user, password));
        return p;
    }

    static String jaas(String user, String password) {
        return "org.apache.kafka.common.security.scram.ScramLoginModule required"
                + " username=\"" + escape(user) + "\""
                + " password=\"" + escape(password) + "\";";
    }

    // 비밀번호에 든 큰따옴표와 역슬래시가 JAAS 문법으로 해석되지 않게 한다
    private static String escape(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    // make-certs.sh 가 만든 실습용 비밀번호 파일을 읽어 user 의 설정을 만든다
    static Properties forUser(String user) throws IOException {
        Properties secrets = secrets();
        return client(user, secrets.getProperty(user.toUpperCase() + "_PASSWORD"),
                WORK.resolve("truststore.p12"), secrets.getProperty("STORE_PASSWORD"));
    }

    static Properties secrets() throws IOException {
        Properties secrets = new Properties();
        try (InputStream in = Files.newInputStream(WORK.resolve("passwords.env"))) {
            secrets.load(in);
        }
        return secrets;
    }
}
