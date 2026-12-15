package com.example.customer;

import java.time.LocalDate;

/** 공통 고객 원장의 고객. 실명번호는 마스킹 값만 담는다. */
public record Customer(String customerNo, String customerName, LocalDate birthDate, String rnMasked,
                       String phone, String address, String status, String mergedInto) {
}
