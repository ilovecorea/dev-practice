package com.example.lock;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Properties;

/**
 * 실습용 라이브러리. 앱이 어느 버전의 rate-util 로 빌드되고 실행되었는지 확인하려고
 * 자기 버전 문자열만 돌려준다.
 */
public class RateUtil {

    /**
     * JAR 안의 rate-util.properties 에서 버전을 읽어 돌려준다.
     * 이 파일의 값은 빌드할 때 Maven 리소스 필터링으로 pom.xml 의 버전이 들어간다.
     */
    public static String version() {
        try (InputStream in = RateUtil.class.getResourceAsStream("/rate-util.properties")) {
            Properties p = new Properties();
            p.load(in);
            return p.getProperty("version");
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
