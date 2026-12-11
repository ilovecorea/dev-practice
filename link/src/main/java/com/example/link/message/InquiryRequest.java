package com.example.link.message;

import java.time.LocalDateTime;

/**
 * 7편 "결과 조회 전문"에서 만든다.
 * transactionNo 는 조회 요청 자신의 새 번호이고, originalNo 는 결과를 물을 원거래의 거래 고유번호다.
 */
// 결과 조회 요청 전문을 담는 Java 객체. 구성 요소의 이름과 순서는 INQUIRY_REQUEST 레이아웃과 같다.
public record InquiryRequest(
        String messageType,
        String workCode,
        long transactionNo,
        LocalDateTime sentAt,
        String responseCode,
        String headerReserved,
        long originalNo,
        String dataReserved) {
}
