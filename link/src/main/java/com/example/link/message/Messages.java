package com.example.link.message;

import static com.example.link.message.FieldSpec.datetime;
import static com.example.link.message.FieldSpec.number;
import static com.example.link.message.FieldSpec.text;

import java.util.ArrayList;
import java.util.List;

/**
 * 3편 "필드와 레이아웃 정의"에서 만들고, 편이 나아가며 레이아웃을 더한다.
 * 이체 요청(3편), 이체 응답(4편), 망 취소 요청(6편), 결과 조회 요청(7편)이 있다.
 * 공통 헤더는 40바이트다. 전문 길이는 이체 요청 140바이트, 이체 응답 120바이트, 망 취소 요청과 결과 조회 요청 100바이트다.
 * 전문 종별 코드는 이체 0200/0210, 망 취소 0400/0410, 결과 조회 0600/0610 이고 뒤쪽이 응답이다.
 */
// 실습 전문 레이아웃을 한곳에 정의한다.
public final class Messages {

    // 공통 헤더 40바이트. 요청과 응답이 같은 헤더를 쓰고, 응답은 요청의 거래 고유번호를 그대로 돌려준다.
    public static final List<FieldSpec> HEADER = List.of(
            text("messageType", "전문 종별 코드", 4),
            text("workCode", "업무 구분 코드", 4),
            number("transactionNo", "거래 고유번호", 10),
            datetime("sentAt", "전송 일시"),
            text("responseCode", "응답 코드", 4),
            text("headerReserved", "헤더 예비", 4));

    // 예비 필드는 뒤에 필드를 더할 때 전체 길이를 바꾸지 않으려고 남겨 둔 자리다.
    public static final Layout TRANSFER_REQUEST = new Layout("이체 요청", Fields.EUC_KR, concat(HEADER, List.of(
            text("fromAccount", "출금 계좌번호", 16),
            number("bankCode", "입금 기관 코드", 3),
            text("toAccount", "입금 계좌번호", 16),
            number("amount", "이체 금액", 13),
            text("receiverName", "받는 분 이름", 20),
            text("memo", "보내는 분 메모", 20),
            text("dataReserved", "데이터 예비", 12))));

    // 망 취소와 결과 조회의 응답도 이 레이아웃을 쓰고, 전문 종별 코드로 구분한다.
    public static final Layout TRANSFER_RESPONSE = new Layout("이체 응답", Fields.EUC_KR, concat(HEADER, List.of(
            text("toAccount", "입금 계좌번호", 16),
            number("amount", "이체 금액", 13),
            text("receiverName", "받는 분 이름", 20),
            datetime("processedAt", "처리 일시"),
            text("dataReserved", "데이터 예비", 17))));

    // 망 취소 요청: 응답을 받지 못한 원거래의 거래 고유번호를 담아 보낸다.
    public static final Layout CANCEL_REQUEST = new Layout("망 취소 요청", Fields.EUC_KR, concat(HEADER, List.of(
            number("originalNo", "원거래 고유번호", 10),
            text("fromAccount", "출금 계좌번호", 16),
            number("amount", "이체 금액", 13),
            text("dataReserved", "데이터 예비", 21))));

    // 결과 조회 요청: 결과가 확정되지 않은 원거래의 처리 결과를 묻는다.
    public static final Layout INQUIRY_REQUEST = new Layout("결과 조회 요청", Fields.EUC_KR, concat(HEADER, List.of(
            number("originalNo", "원거래 고유번호", 10),
            text("dataReserved", "데이터 예비", 50))));

    private Messages() {
    }

    private static List<FieldSpec> concat(List<FieldSpec> a, List<FieldSpec> b) {
        List<FieldSpec> all = new ArrayList<>(a);
        all.addAll(b);
        return all;
    }
}
