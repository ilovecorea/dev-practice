package com.example.core.account;

import com.example.core.common.BizException;
import com.example.core.common.ErrorCode;
import com.example.core.common.Masker;
import com.example.core.common.TxContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class AccountService {

    private static final Logger log = LoggerFactory.getLogger(AccountService.class);

    private final AccountRepository repository;
    private final SerialNumberer numberer;

    public AccountService(AccountRepository repository, SerialNumberer numberer) {
        this.repository = repository;
        this.numberer = numberer;
    }

    /** 계좌 개설: 일련번호를 받아 검증 숫자를 붙인 계좌번호로 잔액 0인 계좌를 만든다. */
    public Account open(TxContext tx, String branch, String product, String holderName) {
        long serial = numberer.next(branch, product);
        String accountNo = AccountNo.of(branch, product, serial);
        repository.insertAccount(accountNo, holderName);
        log.info("계좌 개설 {} {} ({})", accountNo, Masker.maskName(holderName), numberer.mode());
        return new Account(accountNo, holderName, 0);
    }

    public Account inquire(TxContext tx, String accountNo) {
        log.info("{} 잔액 조회 {}", tx.channel(), accountNo);
        return find(accountNo);
    }

    public long totalBalance(TxContext tx) {
        log.info("{} 잔액 합계", tx.channel());
        return repository.sumBalance();
    }

    /** 입금: 잔액을 늘리고 거래 내역을 남긴다. */
    public Account deposit(TxContext tx, String accountNo, long amount, String memo) {
        checkAmount(amount);
        Account account = lock(accountNo);
        long after = account.balance() + amount;
        repository.updateBalance(accountNo, after);
        repository.insertHistory(tx, accountNo, "D", amount, after, memo);
        log.info("입금 {} {}원, 잔액 {}", accountNo, amount, after);
        return new Account(accountNo, account.holderName(), after);
    }

    /** 출금: 잔액이 모자라면 거절하고, 아니면 잔액을 줄이고 거래 내역을 남긴다. */
    public Account withdraw(TxContext tx, String accountNo, long amount, String memo) {
        checkAmount(amount);
        Account account = lock(accountNo);
        if (account.balance() < amount) {
            throw new BizException(ErrorCode.A002);
        }
        long after = account.balance() - amount;
        repository.updateBalance(accountNo, after);
        repository.insertHistory(tx, accountNo, "W", amount, after, memo);
        log.info("출금 {} {}원, 잔액 {}", accountNo, amount, after);
        return new Account(accountNo, account.holderName(), after);
    }

    /** 계좌이체: 출금 계좌에서 빼고 입금 계좌에 더한다. 두 계좌를 모두 잠근 뒤 처리한다. */
    public Account transfer(TxContext tx, String fromNo, String toNo, long amount, String memo) {
        checkAmount(amount);
        if (fromNo.equals(toNo)) {
            throw new BizException(ErrorCode.A004);
        }
        // 교착 상태를 막으려고, 이체 방향과 관계없이 계좌번호가 작은 계좌부터 잠근다.
        Account first = lock(fromNo.compareTo(toNo) < 0 ? fromNo : toNo);
        Account second = lock(fromNo.compareTo(toNo) < 0 ? toNo : fromNo);
        Account from = first.accountNo().equals(fromNo) ? first : second;
        Account to = first.accountNo().equals(fromNo) ? second : first;
        if (from.balance() < amount) {
            throw new BizException(ErrorCode.A002);
        }
        long fromAfter = from.balance() - amount;
        long toAfter = to.balance() + amount;
        repository.updateBalance(fromNo, fromAfter);
        repository.insertHistory(tx, fromNo, "W", amount, fromAfter, memo);
        repository.updateBalance(toNo, toAfter);
        repository.insertHistory(tx, toNo, "D", amount, toAfter, memo);
        log.info("이체 {} -> {} {}원", fromNo, toNo, amount);
        return new Account(fromNo, from.holderName(), fromAfter);
    }

    /**
     * 망 취소: 원거래의 거래 내역을 반대 방향으로 처리한다. 입금은 출금으로, 출금은 입금으로 되돌린다.
     * 되돌린 거래 내역은 취소 거래의 거래 고유번호와 거래 코드로 남긴다.
     */
    public int reverse(TxContext tx, String orgGuid) {
        var rows = repository.findHistoryByGuid(orgGuid);
        // 계좌번호 순서로 잠가 이체 거래와 교착 상태가 생기지 않게 한다.
        rows.stream().map(TxHistory::accountNo).distinct().sorted().forEach(this::lock);
        for (TxHistory h : rows) {
            Account account = find(h.accountNo());
            boolean wasDeposit = h.dcType().equals("D");
            if (wasDeposit && account.balance() < h.amount()) {
                throw new BizException(ErrorCode.A007);
            }
            long after = wasDeposit ? account.balance() - h.amount() : account.balance() + h.amount();
            repository.updateBalance(h.accountNo(), after);
            repository.insertHistory(tx, h.accountNo(), wasDeposit ? "W" : "D", h.amount(), after,
                    "취소 " + orgGuid.substring(Math.max(0, orgGuid.length() - 6)));
        }
        log.info("망 취소 {}: 거래 내역 {}건 되돌림", orgGuid, rows.size());
        return rows.size();
    }

    private Account find(String accountNo) {
        AccountNo.validate(accountNo);
        return repository.findByAccountNo(accountNo)
                .orElseThrow(() -> new BizException(ErrorCode.A001, accountNo));
    }

    /** 잔액을 바꿀 계좌는 잠그고 읽는다. */
    private Account lock(String accountNo) {
        AccountNo.validate(accountNo);
        return repository.findForUpdate(accountNo)
                .orElseThrow(() -> new BizException(ErrorCode.A001, accountNo));
    }

    private static void checkAmount(long amount) {
        if (amount <= 0) {
            throw new BizException(ErrorCode.A003, amount);
        }
    }
}
