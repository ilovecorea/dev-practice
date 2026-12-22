-- 원본 스키마(bank)와 이행한 스키마(bank_new)를 객체, 건수, 금액, 행 해시, 행 차이, ID 열 다음 값, 권한으로 비교한다. sysdba로 실행한다.
alter session set container = ORCLPDB1;
set linesize 200
col owner format a9
col object_type format a12
col tbl format a9
col txn_hash format 99999999999999999999
col grantee format a9

prompt [1] 객체 종류별 개수와 상태
select owner, object_type, status, count(*) cnt
  from dba_objects where owner in ('BANK', 'BANK_NEW')
 group by owner, object_type, status order by object_type, owner;

prompt [2] 테이블별 건수
select 'CUSTOMER' tbl, (select count(*) from bank.customer) bank, (select count(*) from bank_new.customer) bank_new from dual
union all select 'ACCOUNT', (select count(*) from bank.account), (select count(*) from bank_new.account) from dual
union all select 'TXN', (select count(*) from bank.txn), (select count(*) from bank_new.txn) from dual;

prompt [3] 금액 합계
select (select sum(balance) from bank.account) bank_balance,
       (select sum(balance) from bank_new.account) new_balance,
       (select sum(amount) from bank.txn) bank_amount,
       (select sum(amount) from bank_new.txn) new_amount
  from dual;

prompt [4] 행 해시 합계
select 'BANK' owner, sum(ora_hash(txn_id || '|' || account_no || '|' || txn_type || '|' || amount || '|' ||
           balance_after || '|' || to_char(txn_at, 'YYYYMMDDHH24MISSFF6') || '|' || memo)) txn_hash from bank.txn
union all
select 'BANK_NEW', sum(ora_hash(txn_id || '|' || account_no || '|' || txn_type || '|' || amount || '|' ||
           balance_after || '|' || to_char(txn_at, 'YYYYMMDDHH24MISSFF6') || '|' || memo)) from bank_new.txn;

prompt [5] 행 차이(원본에만 있는 행, 대상에만 있는 행)
select 'ACCOUNT' tbl,
       (select count(*) from (select * from bank.account minus select * from bank_new.account)) only_bank,
       (select count(*) from (select * from bank_new.account minus select * from bank.account)) only_new
  from dual
union all
select 'TXN',
       (select count(*) from (select * from bank.txn minus select * from bank_new.txn)),
       (select count(*) from (select * from bank_new.txn minus select * from bank.txn))
  from dual;

prompt [6] ID 열의 시작 값과 현재 최댓값
col table_name format a9
col start_with format a20
select c.owner, c.table_name, regexp_substr(c.identity_options, 'START WITH: [0-9]+') start_with
  from dba_tab_identity_cols c where c.owner in ('BANK', 'BANK_NEW') order by c.table_name, c.owner;
select (select max(txn_id) from bank.txn) bank_max_txn_id, (select max(txn_id) from bank_new.txn) new_max_txn_id from dual;

prompt [7] 받은 객체 권한 수(권한을 준 객체의 소유자별)
col grantee format a9
col obj_owner format a9
select grantee, owner obj_owner, count(*) cnt
  from dba_tab_privs where grantee in ('BANK', 'BANK_NEW')
 group by grantee, owner order by 1, 2;
