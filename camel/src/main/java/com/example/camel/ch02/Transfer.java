package com.example.camel.ch02;

import org.apache.camel.dataformat.bindy.annotation.DataField;
import org.apache.camel.dataformat.bindy.annotation.FixedLengthRecord;

// 이체 전문 40바이트: 거래코드 4 + 계좌번호 10 + 예금주 14 + 금액 12
// crlf: 전문을 만들 때 끝에 붙일 줄바꿈. 기본값은 WINDOWS(\r\n)라서 빈 값으로 바꾼다
@FixedLengthRecord(length = 40, crlf = "")
public class Transfer {

    // pos는 순서가 아니라 시작 위치(1부터)다
    @DataField(pos = 1, length = 4)
    private String txCode;

    @DataField(pos = 5, length = 10)
    private String account;

    // align: 값을 붙이는 쪽(기본값 R). trim: 읽을 때 채움 문자를 지운다
    @DataField(pos = 15, length = 14, align = "L", trim = true)
    private String name;

    @DataField(pos = 29, length = 12, paddingChar = '0')
    private long amount;

    public String getTxCode() { return txCode; }
    public void setTxCode(String txCode) { this.txCode = txCode; }
    public String getAccount() { return account; }
    public void setAccount(String account) { this.account = account; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public long getAmount() { return amount; }
    public void setAmount(long amount) { this.amount = amount; }

    @Override
    public String toString() {
        return "Transfer[" + txCode + ", " + account + ", " + name + ", " + amount + "]";
    }
}
