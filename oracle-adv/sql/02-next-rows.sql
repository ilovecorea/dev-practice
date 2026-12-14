-- 오류가 난 다음에 읽을 100건의 txn_id 범위와, 그 가운데 메모가 바뀐 행 수를 본다.
with o as (select txn_id, memo, row_number() over (order by rowid) rn from txn)
select min(txn_id), max(txn_id), sum(case when memo like '변경 %' then 1 else 0 end) changed
  from o where rn between 238005 and 238104;
