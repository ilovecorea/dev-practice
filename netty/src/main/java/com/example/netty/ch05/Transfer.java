package com.example.netty.ch05;

// 이체 전문 한 건. 값은 만든 뒤 바꾸지 않는다.
public class Transfer {

    final String type;      // 전문 종별 4바이트. 0200 요청, 0210 응답
    final long no;          // 거래 고유번호 10바이트
    final String account;   // 계좌번호 10바이트
    final long amount;      // 금액 13바이트
    final String name;      // 받는 분 10바이트. EUC-KR 한글은 한 글자가 2바이트다.

    Transfer(String type, long no, String account, long amount, String name) {
        this.type = type;
        this.no = no;
        this.account = account;
        this.amount = amount;
        this.name = name;
    }

    @Override
    public String toString() {
        return type + "/" + no + "/" + account + "/" + amount + "/" + name;
    }
}
