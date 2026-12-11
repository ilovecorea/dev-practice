package com.example.link.message;

import java.time.LocalDateTime;

/**
 * 3편 "Java 객체 변환"에서 만든다. 4편부터 9편까지 이체 요청을 보내고 받을 때 쓴다.
 * RecordMapper 가 구성 요소 이름으로 레이아웃의 필드를 찾으므로, 이름이나 순서를 바꾸면 레이아웃도 함께 바꿔야 한다.
 */
// 이체 요청 전문을 담는 Java 객체. 구성 요소의 이름과 순서는 TRANSFER_REQUEST 레이아웃과 같다.
public record TransferRequest(
        String messageType,
        String workCode,
        long transactionNo,
        LocalDateTime sentAt,
        String responseCode,
        String headerReserved,
        String fromAccount,
        int bankCode,
        String toAccount,
        long amount,
        String receiverName,
        String memo,
        String dataReserved) {
}
