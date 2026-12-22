-- 19c 방식: 활성 여부를 BOOLEAN 대신 'Y', 'N'으로 반환하는 함수를 만들고, SQL 문의 SELECT 목록과 WHERE 절에서 호출한다.
create or replace function is_active_yn(p_account_no varchar2) return varchar2 is
  v_status account.status%type;
begin
  select status into v_status from account where account_no = p_account_no;
  return case when v_status = 'ACTIVE' then 'Y' else 'N' end;
end;
/
col active format a6
select account_no, is_active_yn(account_no) active from account where account_no in ('110-000001', '110-000002');
select count(*) from account where is_active_yn(account_no) = 'Y';
drop function is_active_yn;
