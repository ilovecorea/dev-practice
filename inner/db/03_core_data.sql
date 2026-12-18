-- 실습 계좌와 거래 내역. core 사용자로 실행한다. 이름과 주민등록번호는 지어낸 값이다.
insert into account values ('11000000000001', 'C000000001', '김하나', '900101-1234567', 'D001', 'ACTIVE', 3000000, '20260105', systimestamp);
insert into account values ('11000000000002', 'C000000002', '이두리', '920202-2345678', 'D001', 'ACTIVE', 1500000, '20260210', systimestamp);
insert into account values ('11000000000003', 'C000000003', '박세나', '850303-1456789', 'S001', 'ACTIVE', 50000000, '20260315', systimestamp);
insert into account values ('11000000000004', 'C000000001', '김하나', '900101-1234567', 'S001', 'SUSPENDED', 700000, '20260420', systimestamp);
insert into account values ('11000000000005', 'C000000004', '최다섯', '881212-2567890', 'D001', 'CLOSED', 0, '20250101', systimestamp);

-- 거래 내역을 20일 치 만든다. 날짜마다 계좌 1~3에 입금과 출금이 한 건씩 있다.
declare
  v_dt   date := date '2026-11-27';
  v_bal  number;
begin
  for d in 0 .. 19 loop
    for a in 1 .. 3 loop
      for t in 1 .. 2 loop
        v_bal := 1000000 * a + d * 1000 + t;
        insert into tx_hist (tx_no, acct_no, biz_dt, tx_type, amount, balance_after, channel, guid, memo, tx_ts, upd_ts)
        values (to_char(v_dt + d, 'YYYYMMDD') || lpad(tx_seq.nextval, 12, '0'),
                '1100000000000' || a, to_char(v_dt + d, 'YYYYMMDD'),
                case t when 1 then 'DEP' else 'WDR' end,
                case t when 1 then 100000 * a else 30000 * a end,
                v_bal, case mod(d + a, 3) when 0 then 'IB' when 1 then 'MB' else 'BR' end,
                'SEED-' || to_char(v_dt + d, 'YYYYMMDD') || '-' || a || t, null,
                cast(v_dt + d as timestamp) + numtodsinterval(9 + a, 'HOUR') + numtodsinterval(t * 7, 'MINUTE'),
                cast(v_dt + d as timestamp) + numtodsinterval(9 + a, 'HOUR') + numtodsinterval(t * 7, 'MINUTE'));
      end loop;
    end loop;
  end loop;
end;
/
commit;
