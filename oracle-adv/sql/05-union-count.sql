-- 두 조회를 UNION 과 UNION ALL 로 합쳤을 때의 행 수를 비교한다.
select count(*) as union_rows from (
  select account_no from account where product_code = 'TERM'
  union
  select account_no from account where balance > 2000000);
select count(*) as union_all_rows from (
  select account_no from account where product_code = 'TERM'
  union all
  select account_no from account where balance > 2000000);
