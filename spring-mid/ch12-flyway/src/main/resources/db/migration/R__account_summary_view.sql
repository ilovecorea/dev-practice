create or replace view account_summary as
select status, count(*) as account_count, sum(balance) as total_balance, max(balance) as max_balance
from account
group by status;
