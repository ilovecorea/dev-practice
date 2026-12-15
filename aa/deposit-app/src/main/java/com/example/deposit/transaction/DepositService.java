package com.example.deposit.transaction;

import com.example.deposit.common.BizException;
import com.example.deposit.common.BusinessDayCalendar;
import com.example.deposit.common.ErrorCode;
import com.example.deposit.common.Masking;
import com.example.deposit.common.TransactionLog;
import com.example.deposit.common.TransactionLogWriter;
import com.example.deposit.common.TransactionNoGenerator;
import com.example.deposit.data.AccountRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/** 입금 거래를 처리한다. */
@Service
public class DepositService {

    private static final Logger log = LoggerFactory.getLogger(DepositService.class);
    private static final String TRANSACTION_CODE = "DEP";
    private static final String SUCCESS = "0000";
    private static final long LIMIT = 10_000_000L;

    private final AccountRepository accountRepository;
    private final BusinessDayCalendar calendar;
    private final TransactionNoGenerator transactionNoGenerator;
    private final TransactionLogWriter transactionLogWriter;

    public DepositService(AccountRepository accountRepository, BusinessDayCalendar calendar,
            TransactionNoGenerator transactionNoGenerator, TransactionLogWriter transactionLogWriter) {
        this.accountRepository = accountRepository;
        this.calendar = calendar;
        this.transactionNoGenerator = transactionNoGenerator;
        this.transactionLogWriter = transactionLogWriter;
    }

    public long deposit(String accountNo, long amount) {
        String transactionNo = transactionNoGenerator.next();
        log.info("입금 시작 거래번호={} 계좌={} 금액={}", transactionNo, Masking.accountNo(accountNo), amount);
        try {
            if (amount <= 0) {
                throw new BizException(ErrorCode.INVALID_AMOUNT);
            }
            if (amount > LIMIT) {
                throw new BizException(ErrorCode.DEPOSIT_LIMIT_EXCEEDED);
            }
            long balance = accountRepository.findBalance(accountNo)
                    .orElseThrow(() -> new BizException(ErrorCode.ACCOUNT_NOT_FOUND));
            long newBalance = balance + amount;
            accountRepository.updateBalance(accountNo, newBalance);
            writeLog(transactionNo, accountNo, amount, SUCCESS);
            log.info("입금 완료 거래번호={} 계좌={} 잔액={}", transactionNo, Masking.accountNo(accountNo), newBalance);
            return newBalance;
        } catch (BizException e) {
            writeLog(transactionNo, accountNo, amount, e.errorCode().code());
            throw e;
        }
    }

    private void writeLog(String transactionNo, String accountNo, long amount, String resultCode) {
        transactionLogWriter.write(new TransactionLog(transactionNo, calendar.today(), TRANSACTION_CODE,
                accountNo, amount, resultCode));
    }
}
