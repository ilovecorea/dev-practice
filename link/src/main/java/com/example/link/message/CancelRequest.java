package com.example.link.message;

import java.time.LocalDateTime;

/**
 * 6편 "망 취소"에서 만든다.
 * transactionNo 는 취소 요청 자신의 새 번호이고, originalNo 는 취소할 원거래의 거래 고유번호다.
 */
// 망 취소 요청 전문을 담는 Java 객체. 구성 요소의 이름과 순서는 CANCEL_REQUEST 레이아웃과 같다.
public record CancelRequest(
        String messageType,
        String workCode,
        long transactionNo,
        LocalDateTime sentAt,
        String responseCode,
        String headerReserved,
        long originalNo,
        String fromAccount,
        long amount,
        String dataReserved) {
}
