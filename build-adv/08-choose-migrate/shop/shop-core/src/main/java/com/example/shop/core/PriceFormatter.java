package com.example.shop.core;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.text.WordUtils;

/**
 * 상품 가격 표시 문자열을 만든다. commons-lang3 와 commons-text 를 함께 써서,
 * 의존성 제외(exclusions)를 옮긴 뒤에도 두 라이브러리가 클래스패스에 있는지 확인한다.
 */
public final class PriceFormatter {
    // 정적 메서드만 있는 클래스라 객체를 만들지 않는다.
    private PriceFormatter() {
    }

    /**
     * 상품 이름의 앞뒤 공백을 지우고 단어마다 첫 글자를 대문자로 바꾼 뒤, 세 자리마다 쉼표를 넣은 가격을 붙인다.
     */
    public static String label(String name, long price) {
        return WordUtils.capitalizeFully(StringUtils.trim(name)) + " " + String.format("%,d", price);
    }

    /**
     * 리소스 필터링으로 값이 들어간 app.properties 에서 "환경/버전" 문자열을 만든다.
     * 필터링 설정이 빠지면 ${app.env} 같은 자리 표시자가 그대로 나온다.
     */
    public static String env() throws IOException {
        Properties p = new Properties();
        try (InputStream in = PriceFormatter.class.getResourceAsStream("/app.properties")) {
            p.load(in);
        }
        return p.getProperty("app.env") + "/" + p.getProperty("app.version");
    }
}
