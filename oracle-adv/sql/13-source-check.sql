-- 이행 전 원본 스키마(bank)의 건수, 금액 합계, 행 해시 합계를 남긴다. 이행 뒤 같은 값을 대상 스키마에서 구해 비교한다.
col tbl format a10
col txn_hash format 99999999999999999999
select 'CUSTOMER' tbl, count(*) cnt from customer
union all select 'ACCOUNT', count(*) from account
union all select 'TXN', count(*) from txn;

select sum(balance) total_balance from account;

select txn_type, count(*) cnt, sum(amount) total_amount
  from txn group by txn_type order by txn_type;

select sum(ora_hash(txn_id || '|' || account_no || '|' || txn_type || '|' || amount || '|' ||
           balance_after || '|' || to_char(txn_at, 'YYYYMMDDHH24MISSFF6') || '|' || memo)) txn_hash
  from txn;
