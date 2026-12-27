begin;

set local lock_timeout = '10s';

-- An expense that was added once can start repeating later, and one that repeats can stop, from the
-- expense itself. Before, that was only decided when it was added.

-- The bill behind an expense while there still is one, and whether it adds new expenses.
-- `recurring` keeps saying where the expense came from. The new columns are appended, so older
-- clients keep reading the ones they know. The view runs as its caller, who can read a bill when
-- they can read the expense.
create or replace view public.account_expenses_with_shares with (security_invoker = true) as
select e.id, e.household_id, e.account_id, e.title, e.amount_minor, e.paid_by, e.category,
    e.occurred_on, e.created_by, e.version, e.split_method, e.split_values,
    (e.recurring_rule_id is not null) as recurring,
    coalesce((select jsonb_object_agg(s.user_id::text, s.amount_minor)
        from public.expense_shares s where s.expense_id = e.id), '{}'::jsonb) as shares,
    e.created_at, e.original_currency, e.original_amount_minor, e.exchange_rate,
    exists(select 1 from public.expense_receipts r
        where r.expense_id = e.id and r.object_path is not null) as has_receipt,
    bill.id as bill_id,
    coalesce(bill.active, false) as repeats
from public.expenses e
left join public.recurring_expenses bill on bill.id = e.recurring_rule_id
    and bill.deleted_at is null and bill.cancelled_at is null
where e.voided_at is null;

-- Saves an edit and starts or stops the repeating with it, or does neither. Stopping pauses the
-- bill, so starting again carries on with the same one. A new bill starts after today: the months
-- since an older expense may have been written down by hand.
create function loom_private.save_expense_and_repeat(p_id uuid, p_household_id uuid, p_account_id uuid,
    p_title text, p_amount_minor bigint, p_paid_by uuid, p_category text, p_occurred_on date,
    p_repeats boolean, p_shares jsonb, p_version bigint, p_split_method text, p_split_values jsonb,
    p_original_currency text default null, p_original_amount_minor bigint default null,
    p_exchange_rate numeric default null)
returns uuid language plpgsql security definer set search_path = '' as $$
declare
    v_rule uuid;
    v_bill public.recurring_expenses;
    v_day integer := extract(day from p_occurred_on);
    v_today date;
    v_next date;
begin
    perform 1 from public.households where id = p_household_id for update;
    if auth.uid() is null or not loom_private.is_member(p_household_id) then
        raise exception 'expenses.account_access_denied';
    end if;
    if p_repeats is null or p_version is null or p_version < 1 then
        raise exception 'expenses.record_changed';
    end if;
    if p_repeats and p_original_currency is not null then
        raise exception 'expenses.recurring_single_currency';
    end if;
    select recurring_rule_id into v_rule from public.expenses
        where id = p_id and household_id = p_household_id and account_id = p_account_id;
    -- Checks who may, that it is still the version that was read, and everything about the amount.
    perform loom_private.save_account_expense(p_id, p_household_id, p_account_id, p_title,
        p_amount_minor, p_paid_by, p_category, p_occurred_on, v_rule is not null, p_shares,
        p_version, p_split_method, p_split_values, p_original_currency, p_original_amount_minor,
        p_exchange_rate);

    select * into v_bill from public.recurring_expenses
        where id = v_rule and deleted_at is null and cancelled_at is null for update;
    if found then
        -- Sent again, it is as it should be already and nothing happens.
        perform loom_private.control_recurring_expense(p_household_id, v_bill.id,
            case when p_repeats then 'resume' else 'pause' end, v_bill.version);
        return p_id;
    end if;
    if not p_repeats then return p_id; end if;

    -- Somebody who has left can stay in an old expense, but not in a new bill.
    if exists(
        select 1 from (
            select p_paid_by as user_id union select key::uuid from jsonb_each(p_shares)
        ) person
        where not exists(select 1 from loom_private.account_participants m
            where m.account_id = p_account_id and m.user_id = person.user_id and m.active)
    ) then
        raise exception 'expenses.message_all_participants_must_be_current_household_members';
    end if;
    select (now() at time zone time_zone)::date into v_today
        from public.households where id = p_household_id;
    v_next := loom_private.next_month_date(p_occurred_on, v_day);
    if v_next <= v_today then
        -- Its day in this month when that is still to come, or else in the next one.
        v_next := loom_private.next_month_date((v_today - interval '1 month')::date, v_day);
        if v_next <= v_today then v_next := loom_private.next_month_date(v_today, v_day); end if;
    end if;
    insert into public.recurring_expenses(household_id, account_id, title, amount_minor, paid_by,
        category, shares, anchor_day, next_on, created_by, split_method, split_values)
    values (p_household_id, p_account_id, trim(p_title), p_amount_minor, p_paid_by, p_category,
        p_shares, v_day, v_next, auth.uid(), p_split_method, p_split_values)
    returning id into v_rule;
    update public.expenses set recurring_rule_id = v_rule where id = p_id;
    return p_id;
end;
$$;

create function public.save_expense_and_repeat(p_id uuid, p_household_id uuid, p_account_id uuid,
    p_title text, p_amount_minor bigint, p_paid_by uuid, p_category text, p_occurred_on date,
    p_repeats boolean, p_shares jsonb, p_version bigint, p_split_method text, p_split_values jsonb,
    p_original_currency text default null, p_original_amount_minor bigint default null,
    p_exchange_rate numeric default null)
returns uuid language sql security invoker set search_path = '' as $$
    select loom_private.save_expense_and_repeat(p_id, p_household_id, p_account_id, p_title,
        p_amount_minor, p_paid_by, p_category, p_occurred_on, p_repeats, p_shares, p_version,
        p_split_method, p_split_values, p_original_currency, p_original_amount_minor,
        p_exchange_rate);
$$;

revoke all on function
    loom_private.save_expense_and_repeat(uuid, uuid, uuid, text, bigint, uuid, text, date, boolean, jsonb, bigint, text, jsonb, text, bigint, numeric),
    public.save_expense_and_repeat(uuid, uuid, uuid, text, bigint, uuid, text, date, boolean, jsonb, bigint, text, jsonb, text, bigint, numeric)
    from public, anon, service_role;
grant execute on function
    loom_private.save_expense_and_repeat(uuid, uuid, uuid, text, bigint, uuid, text, date, boolean, jsonb, bigint, text, jsonb, text, bigint, numeric),
    public.save_expense_and_repeat(uuid, uuid, uuid, text, bigint, uuid, text, date, boolean, jsonb, bigint, text, jsonb, text, bigint, numeric)
    to authenticated;

commit;
