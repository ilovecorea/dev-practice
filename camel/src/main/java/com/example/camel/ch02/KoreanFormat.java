package com.example.camel.ch02;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import org.apache.camel.dataformat.bindy.Format;

// 1바이트를 1글자로 읽은 문자열(ISO-8859-1)과 한글 문자열을 서로 바꾼다.
public class KoreanFormat implements Format<String> {

    private static final Charset MS949 = Charset.forName("MS949");

    @Override
    public String parse(String bytesAsChars) {
        return new String(bytesAsChars.getBytes(StandardCharsets.ISO_8859_1), MS949);
    }

    @Override
    public String format(String korean) {
        return new String(korean.getBytes(MS949), StandardCharsets.ISO_8859_1);
    }
}
