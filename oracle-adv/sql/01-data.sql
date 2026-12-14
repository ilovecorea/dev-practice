-- 고객 500명, 계좌 1,000개, 거래 50만 건을 넣는다.
insert into customer (customer_name, birth_date)
select '고객' || level, date '1960-01-01' + mod(level * 37, 15000) from dual connect by level <= 500;
insert into account (account_no, customer_id, product_code, balance, interest_rate, opened_on)
select '110-' || lpad(level, 6, '0'), mod(level - 1, 500) + 1,
       case mod(level, 3) when 0 then 'SAVING' when 1 then 'TERM' else 'CHECKING' end,
       1000000, 2.5, date '2025-12-01'
from dual connect by level <= 1000;
-- 계좌마다 거래 500건을 입금, 입금, 출금 순서로 만든다. 입금 2건마다 출금 1건이므로 잔액은 0 밑으로 내려가지 않는다.
insert /*+ append */ into txn (account_no, txn_type, amount, balance_after, txn_at, memo)
select '110-' || lpad(mod(level - 1, 1000) + 1, 6, '0'),
       case when mod(ceil(level / 1000), 3) = 0 then 'WITHDRAW' else 'DEPOSIT' end,
       10000,
       1000000 + 10000 * (ceil(level / 1000) - 2 * floor(ceil(level / 1000) / 3)),
       timestamp '2026-01-01 09:00:00' + numtodsinterval(level * 60, 'SECOND'),
       '실습 거래 ' || level
from dual connect by level <= 500000;
-- 계좌 잔액을 마지막 거래의 거래 후 잔액에 맞춘다.
update account a set balance = (select max(balance_after) keep (dense_rank last order by txn_id) from txn t where t.account_no = a.account_no);
commit;
select count(*) from txn;
