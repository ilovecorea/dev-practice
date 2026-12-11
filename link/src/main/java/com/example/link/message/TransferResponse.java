package com.example.link.message;

import java.time.LocalDateTime;

/**
 * 4편 "이체 응답 전문"에서 만든다. 망 취소(6편)와 결과 조회(7편)의 응답도 이 객체로 받는다.
 * transactionNo 는 요청의 거래 고유번호와 같은 값이라, 보낸 쪽이 응답의 짝을 찾을 때 쓴다.
 */
// 이체 응답 전문을 담는 Java 객체. 구성 요소의 이름과 순서는 TRANSFER_RESPONSE 레이아웃과 같다.
public record TransferResponse(
        String messageType,
        String workCode,
        long transactionNo,
        LocalDateTime sentAt,
        String responseCode,
        String headerReserved,
        String toAccount,
        long amount,
        String receiverName,
        LocalDateTime processedAt,
        String dataReserved) {
}
