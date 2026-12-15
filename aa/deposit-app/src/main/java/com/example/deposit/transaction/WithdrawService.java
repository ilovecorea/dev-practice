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

/** 출금 거래를 처리한다. */
@Service
public class WithdrawService {

    private static final Logger log = LoggerFactory.getLogger(WithdrawService.class);
    private static final String TRANSACTION_CODE = "WDR";
    private static final String SUCCESS = "0000";

    private final AccountRepository accountRepository;
    private final BusinessDayCalendar calendar;
    private final TransactionNoGenerator transactionNoGenerator;
    private final TransactionLogWriter transactionLogWriter;

    public WithdrawService(AccountRepository accountRepository, BusinessDayCalendar calendar,
            TransactionNoGenerator transactionNoGenerator, TransactionLogWriter transactionLogWriter) {
        this.accountRepository = accountRepository;
        this.calendar = calendar;
        this.transactionNoGenerator = transactionNoGenerator;
        this.transactionLogWriter = transactionLogWriter;
    }

    public long withdraw(String accountNo, long amount) {
        String transactionNo = transactionNoGenerator.next();
        log.info("출금 시작 거래번호={} 계좌={} 금액={}", transactionNo, Masking.accountNo(accountNo), amount);
        try {
            long balance = accountRepository.findBalance(accountNo)
                    .orElseThrow(() -> new BizException(ErrorCode.ACCOUNT_NOT_FOUND));
            if (balance < amount) {
                throw new BizException(ErrorCode.INSUFFICIENT_BALANCE);
            }
            long newBalance = balance - amount;
            accountRepository.updateBalance(accountNo, newBalance);
            writeLog(transactionNo, accountNo, amount, SUCCESS);
            log.info("출금 완료 거래번호={} 계좌={} 잔액={}", transactionNo, Masking.accountNo(accountNo), newBalance);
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
