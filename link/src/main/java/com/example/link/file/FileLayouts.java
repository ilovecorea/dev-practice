package com.example.link.file;

import static com.example.link.message.FieldSpec.datetime;
import static com.example.link.message.FieldSpec.number;
import static com.example.link.message.FieldSpec.text;

import com.example.link.message.Fields;
import com.example.link.message.Layout;
import java.util.List;

/**
 * 8편 "레코드 레이아웃"에서 만든다. 전문과 같은 Layout 클래스로 파일 레코드를 정의한다.
 * 파일은 헤더 레코드 한 줄, 데이터 레코드 여러 줄, 트레일러 레코드 한 줄로 이루어진다.
 */
// 일괄 파일의 레코드 레이아웃. 세 레코드 모두 100바이트이고, 레코드마다 줄바꿈(LF) 1바이트를 붙인다.
public final class FileLayouts {

    public static final int RECORD_LENGTH = 100;
    // 파일에서 한 줄이 차지하는 바이트 수. 레코드 100바이트에 줄바꿈 1바이트를 더한다.
    public static final int LINE_LENGTH = RECORD_LENGTH + 1;

    // 헤더 레코드: 파일 맨 앞에 한 번
    public static final Layout HEADER = new Layout("헤더 레코드", Fields.EUC_KR, List.of(
            // 첫 바이트가 레코드 구분이다. 헤더는 H, 데이터는 D, 트레일러는 T 다.
            text("recordType", "레코드 구분", 1),
            text("fileCode", "파일 구분 코드", 4),
            number("businessDate", "업무 기준일", 8),
            number("institutionCode", "기관 코드", 3),
            datetime("createdAt", "파일 생성 일시"),
            text("reserved", "예비", 70)));

    // 데이터 레코드: 거래 한 건마다 한 줄
    public static final Layout DATA = new Layout("데이터 레코드", Fields.EUC_KR, List.of(
            text("recordType", "레코드 구분", 1),
            number("seq", "일련번호", 7),
            number("transactionNo", "거래 고유번호", 10),
            text("fromAccount", "출금 계좌번호", 16),
            text("toAccount", "입금 계좌번호", 16),
            number("amount", "이체 금액", 13),
            text("resultCode", "처리 결과 코드", 4),
            datetime("processedAt", "처리 일시"),
            text("reserved", "예비", 19)));

    // 트레일러 레코드: 파일 맨 끝에 한 번. 데이터 레코드의 건수와 금액 합계를 담는다.
    public static final Layout TRAILER = new Layout("트레일러 레코드", Fields.EUC_KR, List.of(
            text("recordType", "레코드 구분", 1),
            number("recordCount", "데이터 레코드 건수", 7),
            number("totalAmount", "이체 금액 합계", 15),
            text("reserved", "예비", 77)));

    private FileLayouts() {
    }
}
