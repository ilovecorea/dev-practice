package com.example.camel.ch02;

import org.apache.camel.dataformat.bindy.annotation.BindyConverter;
import org.apache.camel.dataformat.bindy.annotation.DataField;
import org.apache.camel.dataformat.bindy.annotation.FixedLengthRecord;

// Transfer 와 같은 전문. 예금주만 KoreanFormat 으로 바꾼다.
// eol: 한글 바이트를 줄바꿈으로 잘못 읽지 않게 줄 구분을 \n 하나로 정한다.
@FixedLengthRecord(length = 40, crlf = "", eol = "\n")
public class KoreanTransfer {

    @DataField(pos = 1, length = 4)
    private String txCode;

    @DataField(pos = 5, length = 10)
    private String account;

    @DataField(pos = 15, length = 14, align = "L", trim = true)
    @BindyConverter(KoreanFormat.class)
    private String name;

    @DataField(pos = 29, length = 12, paddingChar = '0')
    private long amount;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    @Override
    public String toString() {
        return "KoreanTransfer[" + txCode + ", " + account + ", " + name + ", " + amount + "]";
    }
}
