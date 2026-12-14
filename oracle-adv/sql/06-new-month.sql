-- 2027년 1월 거래 6만 건을 일반 INSERT 로 더한다. 통계는 다시 수집하지 않는다.
insert into txn_ch (txn_id, account_no, txn_type, amount, balance_after, txn_at, memo, channel)
select 1000000 + level,
       '110-' || lpad(mod(level, 1000) + 1, 6, '0'),
       'DEPOSIT', 10000, 2690000,
       timestamp '2027-01-01 09:00:00' + numtodsinterval(mod(level, 30 * 24 * 60), 'MINUTE'),
       '실습 거래 ' || level, 'ONLINE'
  from dual connect by level <= 60000;
commit;
