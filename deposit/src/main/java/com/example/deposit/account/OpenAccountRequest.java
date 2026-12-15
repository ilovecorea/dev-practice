package com.example.deposit.account;

/** 계좌 개설 요청. 고객확인 정보(주소, 전화번호)는 신규 고객이거나 고객확인 기한이 된 고객에게만 필요하다. */
public record OpenAccountRequest(
        String customerName,
        String realNameType,
        String realNameNo,
        String address,
        String phone,
        String email,
        String productCode,
        Integer termMonths) {
}
