begin;

-- What each person's share of an account came to in a calendar month, for the line under the
-- balance in Money. The client only ever holds a page of the ledger, so it cannot add this up.
-- Like account_balances it is a security-invoker view, so callers keep the expenses read policy
-- (their own households only), and voided expenses are left out. Shares always add up to the
-- expense, so their sum over everyone is what the account spent.
create view public.account_month_spending with (security_invoker = true) as
select e.household_id, e.account_id, date_trunc('month', e.occurred_on)::date as month,
       s.user_id, sum(s.amount_minor)::bigint as share_minor
from public.expenses e
join public.expense_shares s on s.expense_id = e.id
where e.voided_at is null and e.account_id is not null
group by e.household_id, e.account_id, date_trunc('month', e.occurred_on)::date, s.user_id;
revoke all on public.account_month_spending from public, anon;
grant select on public.account_month_spending to authenticated, service_role;

commit;
