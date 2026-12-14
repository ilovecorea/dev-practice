-- 거래 테이블을 복사해 거래 채널 열을 더한다. 채널 값은 ONLINE 90%, ATM 9.9%, BRANCH 0.1%로 치우치게 넣는다.
create table txn_ch as
select t.*,
       case when mod(txn_id, 1000) = 0 then 'BRANCH'
            when mod(txn_id, 10) = 0 then 'ATM'
            else 'ONLINE' end as channel
  from txn t;
create index txn_ch_channel_ix on txn_ch (channel);
select channel, count(*) from txn_ch group by channel order by 2 desc;
