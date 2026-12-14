-- 계좌 이체 패키지의 명세(spec)와 본문(body)을 만든다. 명세에는 외부에서 호출하는 이름만, 본문에는 처리 내용을 둔다.
create or replace package acct_pkg as
  g_call_count number := 0;  -- 이 세션에서 transfer를 부른 횟수(패키지 상태)
  procedure transfer(p_from varchar2, p_to varchar2, p_amount number);
  function balance_of(p_account_no varchar2) return number;
end acct_pkg;
/
create or replace package body acct_pkg as
  -- 잔액을 바꾸고 거래 내역을 한 건 남긴다. 잔액이 모자라면 오류를 발생시킨다.
  procedure move(p_account_no varchar2, p_type varchar2, p_amount number) is
    v_balance account.balance%type;
  begin
    select balance into v_balance from account
     where account_no = p_account_no for update;
    if p_type = 'WITHDRAW' and v_balance < p_amount then
      raise_application_error(-20001, '잔액 부족: ' || p_account_no);
    end if;
    v_balance := v_balance + case p_type when 'DEPOSIT' then p_amount else -p_amount end;
    update account set balance = v_balance where account_no = p_account_no;
    insert into txn (account_no, txn_type, amount, balance_after, txn_at, memo)
    values (p_account_no, p_type, p_amount, v_balance, systimestamp, 'acct_pkg.transfer');
  exception
    when no_data_found then
      raise_application_error(-20002, '계좌 없음: ' || p_account_no);
  end move;

  procedure transfer(p_from varchar2, p_to varchar2, p_amount number) is
  begin
    g_call_count := g_call_count + 1;
    move(p_from, 'WITHDRAW', p_amount);
    move(p_to, 'DEPOSIT', p_amount);
  end transfer;

  function balance_of(p_account_no varchar2) return number is
    v_balance account.balance%type;
  begin
    select balance into v_balance from account where account_no = p_account_no;
    return v_balance;
  end balance_of;
end acct_pkg;
/
show errors
