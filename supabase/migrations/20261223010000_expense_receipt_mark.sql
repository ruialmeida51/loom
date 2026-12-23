begin;

-- Money's list says which expenses have a receipt photo. The new column is appended, so older
-- clients keep reading the ones they know. The view runs as its caller, who can read a receipt
-- row exactly when they can read its expense.
create or replace view public.account_expenses_with_shares with (security_invoker = true) as
select id, household_id, account_id, title, amount_minor, paid_by, category, occurred_on, created_by, version,
    split_method, split_values, (recurring_rule_id is not null) as recurring,
    coalesce((select jsonb_object_agg(s.user_id::text, s.amount_minor)
        from public.expense_shares s where s.expense_id = e.id), '{}'::jsonb) as shares,
    created_at, original_currency, original_amount_minor, exchange_rate,
    exists(select 1 from public.expense_receipts r
        where r.expense_id = e.id and r.object_path is not null) as has_receipt
from public.expenses e
where voided_at is null;

commit;
