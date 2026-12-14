-- BOOLEAN을 돌려주는 PL/SQL 함수를 만들고, SQL 문에서 바로 부를 수 있는지 본다.
create or replace function is_active(p_account_no varchar2) return boolean is
  v_status account.status%type;
begin
  select status into v_status from account where account_no = p_account_no;
  return v_status = 'ACTIVE';
end;
/
select account_no, is_active(account_no) active from account where account_no in ('110-000001', '110-000002');
select count(*) from account where is_active(account_no);
drop function is_active;
