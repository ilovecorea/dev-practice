package com.example.trouble;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TransferController {

    static class Account {
        final String no;
        long balance = 1_000_000;
        final ReentrantLock lock = new ReentrantLock();
        Account(String no) { this.no = no; }
    }

    private final Map<String, Account> accounts = new ConcurrentHashMap<>();
    private final Object ledger = new Object();

    private Account account(String no) {
        return accounts.computeIfAbsent(no, Account::new);
    }

    // 출금 계좌를 먼저 잠그고, 입금 계좌를 잠근다. 두 요청이 반대 방향이면 데드락이 난다.
    @PostMapping("/api/transfer")
    public Map<String, Object> transfer(@RequestParam String from, @RequestParam String to,
                                        @RequestParam long amount) throws InterruptedException {
        Account a = account(from);
        Account b = account(to);
        synchronized (a) {
            Thread.sleep(100); // 출금 계좌 검증에 걸리는 시간
            synchronized (b) {
                a.balance -= amount;
                b.balance += amount;
            }
        }
        return Map.of("from", from, "to", to, "amount", amount);
    }

    // 같은 이체를 ReentrantLock 으로 처리한다.
    @PostMapping("/api/transfer-lock")
    public Map<String, Object> transferLock(@RequestParam String from, @RequestParam String to,
                                            @RequestParam long amount) throws InterruptedException {
        Account a = account(from);
        Account b = account(to);
        a.lock.lock();
        try {
            Thread.sleep(100);
            b.lock.lock();
            try {
                a.balance -= amount;
                b.balance += amount;
            } finally {
                b.lock.unlock();
            }
        } finally {
            a.lock.unlock();
        }
        return Map.of("from", from, "to", to, "amount", amount);
    }

    // 계좌 번호 순서로 잠그고, 잠금을 3초까지만 기다린다.
    @PostMapping("/api/transfer-safe")
    public Map<String, Object> transferSafe(@RequestParam String from, @RequestParam String to,
                                            @RequestParam long amount) throws InterruptedException {
        Account a = account(from);
        Account b = account(to);
        Account first = from.compareTo(to) < 0 ? a : b;
        Account second = first == a ? b : a;
        if (!first.lock.tryLock(3, TimeUnit.SECONDS)) {
            throw new IllegalStateException("lock timeout: " + first.no);
        }
        try {
            Thread.sleep(100);
            if (!second.lock.tryLock(3, TimeUnit.SECONDS)) {
                throw new IllegalStateException("lock timeout: " + second.no);
            }
            try {
                a.balance -= amount;
                b.balance += amount;
            } finally {
                second.lock.unlock();
            }
        } finally {
            first.lock.unlock();
        }
        return Map.of("from", from, "to", to, "amount", amount);
    }

    // 거래 기록을 한 객체로 잠그고 2초 동안 쓴다. 동시에 들어온 요청은 잠금을 기다린다.
    @PostMapping("/api/ledger")
    public Map<String, Object> writeLedger(@RequestParam long id) throws InterruptedException {
        synchronized (ledger) {
            Thread.sleep(2_000); // 거래 기록 파일 쓰기에 2초가 걸린다고 가정한다
        }
        return Map.of("id", id, "status", "written");
    }
}
