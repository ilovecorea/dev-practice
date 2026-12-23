package com.example.core.common;

import java.sql.SQLException;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Optional;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.dao.QueryTimeoutException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/** 거래 코드를 보고 알맞은 거래 처리기를 호출한다. */
@Component
public class TxDispatcher {

    private static final Logger log = LoggerFactory.getLogger(TxDispatcher.class);

    private final Map<String, TxHandler> handlers = new HashMap<>();
    private final TransactionTemplate txTemplate;
    private final TxGuidStore guidStore;
    private final TxLogWriter txLog;
    private final String logMode;
    private final BusinessDay businessDay;
    private final Clock clock;

    public TxDispatcher(List<TxHandler> handlerList, PlatformTransactionManager txManager, TxGuidStore guidStore,
                        TxLogWriter txLog, @Value("${core.txlog.mode:after}") String logMode,
                        BusinessDay businessDay, Clock clock) {
        this.businessDay = businessDay;
        this.clock = clock;
        this.txLog = txLog;
        this.logMode = logMode;
        this.txTemplate = new TransactionTemplate(txManager);
        this.txTemplate.setTimeout(5); // 거래 하나는 5초 안에 끝나야 한다. 넘으면 SQL을 취소하고 롤백한다.
        this.guidStore = guidStore;
        for (TxHandler h : handlerList) {
            TxHandler before = handlers.put(h.txCode(), h);
            if (before != null) {
                throw new IllegalStateException("거래 코드 중복: " + h.txCode() + " "
                        + before.getClass().getSimpleName() + ", " + h.getClass().getSimpleName());
            }
        }
        log.info("거래 처리기 {}개 등록: {}", handlers.size(), handlers.keySet().stream().sorted().toList());
    }

    public TxResponse dispatch(TxRequest request) {
        TxHeader header = request.header();
        // 이 스레드에서 남기는 모든 로그에 거래 고유번호가 찍히게 한다.
        MDC.put("guid", header == null || header.guid() == null ? "-" : header.guid());
        try {
            return process(request, header);
        } finally {
            MDC.remove("guid");
        }
    }

    private TxResponse process(TxRequest request, TxHeader header) {
        if (header == null || isBlank(header.txCode()) || isBlank(header.channel()) || isBlank(header.guid())) {
            return reject(header, ErrorCode.C001);
        }
        TxHandler handler = handlers.get(header.txCode());
        if (handler == null) {
            return reject(header, ErrorCode.C002, header.txCode());
        }
        if (!handler.channels().contains(header.channel())) {
            return reject(header, ErrorCode.C003, header.channel());
        }
        // 거래 시간 통제: 채널마다 정한 시간과 휴일 규칙을 검사한다.
        LocalDateTime now = LocalDateTime.now(clock);
        Optional<BizException> closed = businessDay.checkTime(header.channel(), now);
        if (closed.isPresent()) {
            return reject(header, closed.get());
        }
        TxContext tx = TxContext.of(header, now, businessDay.bizDate());
        long start = System.nanoTime();
        log.info("{} {} 시작", tx.txCode(), tx.channel());
        Map<String, Object> reqBody = request.body() == null ? Map.of() : request.body();
        TxResponse response;
        try {
            // 거래 하나를 트랜잭션 하나로 처리한다. 처리기가 예외를 던지면 모두 롤백한다.
            response = txTemplate.execute(status -> {
                if (logMode.equals("after")) {
                    return handleInTx(handler, tx, header, reqBody);
                }
                // 비교용(inside): 거래 트랜잭션 안에서 거래 로그를 남긴다.
                try {
                    TxResponse r = handleInTx(handler, tx, header, reqBody);
                    txLog.writeInCurrentTx(tx, reqBody, r, elapsed(start));
                    return r;
                } catch (RuntimeException e) {
                    txLog.writeInCurrentTx(tx, reqBody, toResponse(header, e), elapsed(start));
                    throw e;
                }
            });
            log.info("{} {} {}ms", tx.txCode(), response.resultCode(), elapsed(start));
        } catch (BizException e) {
            // 업무 오류: 메시지를 그대로 응답하고, 로그에는 한 줄만 남긴다.
            log.warn("{} {} {}ms: {}", tx.txCode(), e.errorCode().code(), elapsed(start), e.getMessage());
            response = toResponse(header, e);
        } catch (RuntimeException e) {
            // 시스템 오류: 응답에는 오류 코드와 정해진 메시지만 주고, 상세 내용과 스택 트레이스는 로그에 남긴다.
            response = toResponse(header, e);
            log.error("{} {} {}ms", tx.txCode(), response.resultCode(), elapsed(start), e);
        }
        if (logMode.equals("after")) {
            // 거래 트랜잭션이 커밋이나 롤백으로 끝난 뒤, 새 트랜잭션에서 거래 로그를 남긴다.
            try {
                txLog.writeInNewTx(tx, reqBody, response, elapsed(start));
            } catch (RuntimeException e) {
                // 거래는 이미 끝났으므로, 거래 로그를 남기지 못해도 응답은 그대로 돌려준다.
                log.error("거래 로그 기록 실패 {} {}", tx.txCode(), response.resultCode(), e);
            }
        }
        return response;
    }

    private TxResponse handleInTx(TxHandler handler, TxContext tx, TxHeader header, Map<String, Object> reqBody) {
        if (handler.preventDuplicate() && !guidStore.claim(tx.txId(), tx.txCode())) {
            return replay(header);
        }
        Object body = handler.handle(tx, reqBody);
        if (handler.preventDuplicate()) {
            guidStore.complete(tx.txId(), "0000", body);
        }
        return TxResponse.ok(header, body);
    }

    /** 예외를 응답으로 바꾼다. 업무 오류는 메시지를 그대로, 시스템 오류는 정해진 메시지만 쓴다. */
    private static TxResponse toResponse(TxHeader header, RuntimeException e) {
        if (e instanceof BizException biz) {
            return new TxResponse(header, biz.errorCode().code(), biz.getMessage(), null);
        }
        return TxResponse.fail(header, systemErrorCode(e));
    }

    /** 이미 처리한 거래 고유번호: 처음 처리한 결과를 그대로 돌려준다. */
    private TxResponse replay(TxHeader header) {
        TxGuidStore.Done done = guidStore.find(header.guid()).orElseThrow();
        if (!done.txCode().equals(header.txCode())) {
            return reject(header, ErrorCode.C004, header.guid());
        }
        if ("CNCL".equals(done.resultCode())) {
            log.info("취소된 거래 고유번호");
            return TxResponse.fail(header, "CNCL", "취소된 거래입니다");
        }
        log.info("이미 처리한 거래 고유번호, 처음 결과로 응답");
        return new TxResponse(header, done.resultCode(), "이미 처리된 거래입니다", done.body());
    }

    /** 처리기를 호출하기 전에 거절한 요청도 로그에 남긴다. 헤더가 없으면 거래 코드 자리에 '-' 를 쓴다. */
    private static TxResponse reject(TxHeader header, BizException e) {
        log.warn("{} {}: {}", header.txCode(), e.errorCode().code(), e.getMessage());
        return new TxResponse(header, e.errorCode().code(), e.getMessage(), null);
    }

    private static TxResponse reject(TxHeader header, ErrorCode code, Object... args) {
        TxResponse response = TxResponse.fail(header, code, args);
        log.warn("{} {}: {}", header == null ? "-" : header.txCode(),
                code.code(), response.resultMessage());
        return response;
    }

    /** 잠금 대기 시간 초과의 Oracle 오류 번호. 19c는 ORA-30006, 26ai는 ORA-00054를 돌려준다. */
    private static final Set<Integer> LOCK_TIMEOUT_CODES = Set.of(54, 30006);

    /** 시스템 오류를 예외 종류와 Oracle 오류 번호로 나눈다. */
    private static ErrorCode systemErrorCode(RuntimeException e) {
        if (e instanceof QueryTimeoutException) {
            return ErrorCode.S002;
        }
        if (e instanceof PessimisticLockingFailureException
                || e.getCause() instanceof SQLException sql && LOCK_TIMEOUT_CODES.contains(sql.getErrorCode())) {
            return ErrorCode.S003;
        }
        return ErrorCode.S001;
    }

    private static long elapsed(long start) {
        return (System.nanoTime() - start) / 1_000_000;
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
