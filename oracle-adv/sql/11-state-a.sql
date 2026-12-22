-- 세션 A: 패키지를 호출해 패키지 상태(g_call_count)를 만든 뒤 20초 기다렸다가 다시 호출한다. 기다리는 동안 세션 B가 패키지 본문을 다시 컴파일한다.
set serveroutput on
exec acct_pkg.transfer('110-000001', '110-000002', 1000)
exec dbms_output.put_line('call count: ' || acct_pkg.g_call_count)
exec dbms_session.sleep(20)
exec acct_pkg.transfer('110-000001', '110-000002', 1000)
exec acct_pkg.transfer('110-000001', '110-000002', 1000)
set serveroutput on
exec dbms_output.put_line('call count: ' || acct_pkg.g_call_count)
rollback;
