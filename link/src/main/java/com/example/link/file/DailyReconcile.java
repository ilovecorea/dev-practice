package com.example.link.file;

import com.example.link.message.MessageFormatException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 8편 "은행 역할의 프로그램"에서 만든다. InstitutionFile 로 파일을 보낸 뒤 실행한다.
 * 수신 폴더는 work/file-link/inbox 다. 실습 폴더(link-practice)에서 실행한다.
 *
 * 실행: ./gradlew -q installDist 로 빌드한 뒤
 *   java -cp 'build/install/link-practice/lib/*' com.example.link.file.DailyReconcile [단계]
 * 단계: reconcile(파일 검증과 대사, 기본값), check(파일 검증만)
 */
// 8편 실습: 은행(계정계) 역할. 수신 폴더의 일괄 파일을 검증하고, 계정계의 타행 이체 내역과 대사한다.
public class DailyReconcile {

    static final long BUSINESS_DATE = 20261209;
    static final Path INBOX = Path.of("work/file-link/inbox");

    // 계정계에 남은 타행 이체 내역: 거래 고유번호, 금액, 거래 상태
    record Ledger(long no, long amount, String status) {
    }

    // 401, 402, 101, 301, 501번은 7편 실습의 거래다. 6xx 는 8편에서 더한 거래이고,
    // 대외 기관 파일(InstitutionFile)과 금액이나 상태가 다른 거래가 섞여 있다.
    static final List<Ledger> LEDGER = List.of(
            new Ledger(401, 100_000, "완료"),
            new Ledger(402, 100_000, "출금 취소"),
            new Ledger(101, 100_000, "완료"),
            new Ledger(301, 100_000, "출금 취소"),
            new Ledger(501, 100_000, "완료"),
            new Ledger(601, 50_000, "출금 취소"),
            new Ledger(602, 40_000, "완료"),
            new Ledger(603, 75_000, "완료"),
            new Ledger(604, 30_000, "완료"),
            new Ledger(605, 20_000, "결과 미확정"));

    public static void main(String[] args) throws IOException {
        String step = args.length > 0 ? args[0] : "reconcile";
        // 최종 이름의 파일만 읽는다. 보내는 쪽이 쓰는 중인 .tmp 파일은 읽지 않는다.
        Path file = INBOX.resolve("TRF1_" + BUSINESS_DATE + ".dat");
        if (!Files.exists(file)) {
            System.out.println("받은 파일 없음: " + file);
            return;
        }
        BatchFile.Contents contents;
        try {
            contents = BatchFile.read(file, BUSINESS_DATE);
        } catch (MessageFormatException e) {
            System.out.println("검증 실패: " + e.getMessage());
            return;
        }
        System.out.println("검증 통과: 업무 기준일 " + contents.header().get("businessDate")
                + ", 데이터 " + contents.trailer().get("recordCount") + "건, 금액 합계 " + contents.trailer().get("totalAmount"));
        if (step.equals("reconcile")) {
            reconcile(contents.data());
        }
    }

    // 거래 고유번호로 양쪽을 맞춰 보고, 거래마다 대사 결과를 정한다.
    static void reconcile(List<Map<String, Object>> data) {
        Map<Long, Map<String, Object>> inst = new LinkedHashMap<>();
        for (Map<String, Object> d : data) {
            inst.put((Long) d.get("transactionNo"), d);
        }
        Map<Long, Ledger> bank = new LinkedHashMap<>();
        for (Ledger l : LEDGER) {
            bank.put(l.no(), l);
        }
        // 한쪽에만 있는 거래도 봐야 하므로 양쪽 거래 고유번호를 합친다.
        Set<Long> all = new LinkedHashSet<>(bank.keySet());
        all.addAll(inst.keySet());

        long bankTotal = 0;
        long instTotal = 0;
        int mismatches = 0;
        int unknown = 0;
        System.out.println(pad("거래번호", 10) + pad("계정계", 20) + pad("대외 기관", 14) + "대사 결과");
        for (long no : all) {
            Ledger b = bank.get(no);
            Map<String, Object> i = inst.get(no);
            // 대외 기관 파일에 있어도 처리 결과 코드가 0000 인 거래만 입금된 것으로 본다.
            boolean instDone = i != null && "0000".equals(i.get("resultCode"));
            long instAmount = i == null ? 0 : (long) i.get("amount");
            // 합계는 양쪽에서 돈이 실제로 나가고 들어온 거래만 더한다.
            if (b != null && b.status().equals("완료")) {
                bankTotal += b.amount();
            }
            if (instDone) {
                instTotal += instAmount;
            }
            String result = judge(b, i, instDone, instAmount);
            if (result.startsWith("불일치")) {
                mismatches++;
            } else if (result.startsWith("결과 확정")) {
                unknown++;
            }
            String left = b == null ? "없음" : b.status() + " " + b.amount();
            String right = i == null ? "없음" : i.get("resultCode") + " " + instAmount;
            System.out.println(pad(Long.toString(no), 10) + pad(left, 20) + pad(right, 14) + result);
        }
        // 합계의 차이가 0 이어도 거래별로는 다를 수 있다. 그래서 거래 고유번호별 결과를 함께 본다.
        System.out.println("계정계 완료 합계 " + bankTotal + ", 대외 기관 처리 합계 " + instTotal + ", 차이 " + (instTotal - bankTotal));
        System.out.println("불일치 " + mismatches + "건, 결과 확정 필요 " + unknown + "건");
    }

    // 한글은 화면에서 두 칸을 차지하므로, 칸 수를 세어 공백으로 채운다.
    static String pad(String text, int width) {
        int cols = text.codePoints().map(c -> c >= 0xAC00 && c <= 0xD7A3 ? 2 : 1).sum();
        return text + " ".repeat(Math.max(1, width - cols));
    }

    // 거래 한 건의 대사 결과를 정한다. 계정계 상태와 대외 기관의 처리 여부, 금액을 차례로 비교한다.
    static String judge(Ledger b, Map<String, Object> i, boolean instDone, long instAmount) {
        if (b == null) {
            return "불일치: 계정계에 거래 없음";
        }
        // 결과 미확정 거래는 불일치가 아니다. 대외 기관 파일의 결과로 상태를 확정할 대상이다.
        if (b.status().equals("결과 미확정")) {
            return instDone ? "결과 확정 필요: 대외 기관 처리 완료" : "결과 확정 필요: 대외 기관 미처리";
        }
        boolean bankDone = b.status().equals("완료");
        if (bankDone && !instDone) {
            return "불일치: 출금만 되고 입금 안 됨";
        }
        if (!bankDone && instDone) {
            return "불일치: 출금 취소했는데 입금됨";
        }
        if (bankDone && b.amount() != instAmount) {
            return "불일치: 금액 다름";
        }
        return "일치";
    }
}
