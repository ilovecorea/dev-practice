package com.example.inner.info;

import java.util.Arrays;

/** 작업 이름을 받아 해당 프로그램을 실행한다. */
public final class Main {
    public static void main(String[] args) {
        try {
            run(args);
        } catch (Exception e) {
            // 실패하면 원인 한 줄을 표준 오류로 찍고 종료 코드 1로 끝낸다. 작업 스케줄러는 종료 코드로 실패를 안다.
            System.err.println("작업 실패: " + e.getMessage());
            System.exit(1);
        }
    }

    /** 작업을 실행한다. 실패하면 예외를 그대로 던진다. 통합 테스트는 이 메서드를 부른다. */
    public static void run(String[] args) throws Exception {
        if (args.length == 0) {
            System.out.println("""
                    사용: java -jar info-batch.jar <작업> [인자]
                      account-extract <기준일>     계좌 전체 추출(파일)          6편
                      account-load <파일>          계좌 파일 적재                6편
                      tx-extract <영업일>          거래 내역 영업일분 추출(파일)  6편
                      tx-load <파일>               거래 내역 파일 적재           6편
                      tx-direct <영업일>           거래 내역 DB 직접 적재         6편
                      ts-cdc [겹침 초]             변경 시각 컬럼 방식 변경분 적재 7편
                      log-cdc                      리두 로그 방식 변경분 적재      7편
                      reconcile <영업일>           원장과 정보계 대조            8편
                      resend <영업일>              빠진 거래 다시 적재           8편
                      lag-check [기준 초]          적재 지연 점검                9편
                      schema-check                 원장과 정보계 컬럼 비교        9편
                      pii-scan                     정보계 개인정보 점검          9편""");
            return;
        }
        String[] rest = Arrays.copyOfRange(args, 1, args.length);
        switch (args[0]) {
            case "account-extract" -> FileJobs.accountExtract(rest[0]);
            case "account-load" -> FileJobs.accountLoad(rest[0]);
            case "tx-extract" -> FileJobs.txExtract(rest[0]);
            case "tx-load" -> FileJobs.txLoad(rest[0]);
            case "tx-direct" -> FileJobs.txDirect(rest[0]);
            case "ts-cdc" -> TimestampCdc.run(rest.length > 0 ? Integer.parseInt(rest[0]) : 0);
            case "log-cdc" -> LogMinerCdc.run();
            case "reconcile" -> Reconcile.run(rest[0]);
            case "resend" -> Reconcile.resend(rest[0]);
            case "lag-check" -> Operation.lagCheck(rest.length > 0 ? Integer.parseInt(rest[0]) : 300);
            case "schema-check" -> Operation.schemaCheck();
            case "pii-scan" -> Operation.piiScan();
            default -> throw new IllegalArgumentException("모르는 작업: " + args[0]);
        }
    }
}
