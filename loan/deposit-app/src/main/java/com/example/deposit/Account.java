package com.example.deposit;

/** 수신 계좌. productType은 DEMAND(입출금이 자유로운 예금) 또는 TIME(정기예금)이다. 금액은 원 단위 정수다. */
public record Account(String accountNo, String customerNo, String productType, long balance, String status) {
}
