begin;

set local lock_timeout = '10s';

-- An expense that was added once can start repeating later, and one that repeats can stop, from the
-- expense itself.

-- The bill behind an expense while there still is one, whether it adds new expenses, and whether
-- the reader may stop and start it, by the same rule as control_recurring_expense.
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
    coalesce(bill.active, false) as repeats,
    (bill.id is null or (select auth.uid()) in (bill.created_by, bill.paid_by)
        or loom_private.is_owner(e.household_id)) as manages_bill
from public.expenses e
left join public.recurring_expenses bill on bill.id = e.recurring_rule_id
    and bill.deleted_at is null and bill.cancelled_at is null
where e.voided_at is null;

-- The next time a day of the month comes after p_after. A day that a month doesn't have is its last.
create function loom_private.next_day_after(p_after date, p_day integer) returns date
language sql immutable set search_path = '' as $$
    select case when this_month > p_after then this_month
        else loom_private.next_month_date(p_after, p_day) end
    from (select (date_trunc('month', p_after)::date - 1) + least(p_day,
        extract(day from date_trunc('month', p_after) + interval '1 month - 1 day')::integer)
        as this_month) dates;
$$;

-- The same as before, with the next day worked out in one place.
create or replace function loom_private.control_recurring_expense(p_household_id uuid, p_id uuid, p_action text, p_version bigint)
returns public.recurring_expenses language plpgsql security definer set search_path = '' as $$
declare row public.recurring_expenses; v_today date;
begin
    perform 1 from public.households where id = p_household_id for update;
    if auth.uid() is null or not loom_private.is_member(p_household_id) then raise exception 'expenses.message_household_access_denied'; end if;
    select * into row from public.recurring_expenses where id=p_id and household_id=p_household_id for update;
    if not found or row.deleted_at is not null then raise exception 'expenses.message_this_recurring_expense_no_longer_exists'; end if;
    if auth.uid() not in(row.created_by,row.paid_by) and not loom_private.is_owner(p_household_id) then raise exception 'expenses.message_only_the_payer_creator_or_household_owner_can_manage'; end if;
    if p_action is null or p_action not in('pause','resume','cancel') or p_version is null then raise exception 'expenses.message_choose_a_valid_schedule_action'; end if;
    if p_action='cancel' and row.cancelled_at is not null or p_action='pause' and not row.active and row.cancelled_at is null or p_action='resume' and row.active then return row; end if;
    if row.cancelled_at is not null then raise exception 'expenses.message_a_cancelled_schedule_cannot_be_resumed'; end if;
    if row.version<>p_version then raise exception 'expenses.message_this_schedule_changed_refresh_and_try_again'; end if;
    if p_action='resume' and exists(select 1 from public.expense_accounts where id=row.account_id and archived) then raise exception 'expenses.account_archived'; end if;
    if p_action='resume' and exists(
        select 1 from public.expense_account_guests g
        where g.account_id=row.account_id and g.removed_at is not null
            and (g.id=row.paid_by or row.shares ? g.id::text)
    ) then raise exception 'expenses.message_all_participants_must_be_current_household_members'; end if;
    if p_action='resume' then
        select (now() at time zone time_zone)::date into v_today from public.households where id=p_household_id;
        if row.next_on<=v_today then row.next_on:=loom_private.next_day_after(v_today,row.anchor_day); end if;
    end if;
    update public.recurring_expenses set active=(p_action='resume'),cancelled_at=case when p_action='cancel' then now() else null end,next_on=row.next_on where id=p_id returning * into row;
    return row;
end;
$$;

-- Saves an edit and starts or stops the repeating with it, or does neither. Stopping pauses the
-- bill, so starting again carries on with the same one. A new bill starts after today: the months
-- since an older expense may have been written down by hand.
create function loom_private.save_expense_and_set_repeat(p_id uuid, p_household_id uuid, p_account_id uuid,
    p_title text, p_amount_minor bigint, p_paid_by uuid, p_category text, p_occurred_on date,
    p_repeats boolean, p_shares jsonb, p_version bigint, p_split_method text, p_split_values jsonb,
    p_original_currency text default null, p_original_amount_minor bigint default null,
    p_exchange_rate numeric default null)
returns uuid language plpgsql security definer set search_path = '' as $$
declare
    v_expense public.expenses;
    v_bill_id uuid;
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
    select * into v_expense from public.expenses
        where id = p_id and household_id = p_household_id and account_id = p_account_id;
    v_bill_id := v_expense.recurring_rule_id;
    -- Checks who may, that it is still the version that was read, and everything about the amount.
    perform loom_private.save_account_expense(p_id, p_household_id, p_account_id, p_title,
        p_amount_minor, p_paid_by, p_category, p_occurred_on, v_bill_id is not null, p_shares,
        p_version, p_split_method, p_split_values, p_original_currency, p_original_amount_minor,
        p_exchange_rate);

    select * into v_bill from public.recurring_expenses
        where id = v_bill_id and deleted_at is null and cancelled_at is null for update;
    if found then
        -- Sent again, it is as it should be already and nothing happens.
        perform loom_private.control_recurring_expense(p_household_id, v_bill.id,
            case when p_repeats then 'resume' else 'pause' end, v_bill.version);
        return p_id;
    end if;
    if not p_repeats then return p_id; end if;

    -- save_account_expense answers an edit that is sent again before it asks who sends it.
    if auth.uid() not in (v_expense.created_by, v_expense.paid_by)
        and not loom_private.is_owner(p_household_id) then
        raise exception 'expenses.account_access_denied';
    end if;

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
    if v_next <= v_today then v_next := loom_private.next_day_after(v_today, v_day); end if;
    insert into public.recurring_expenses(household_id, account_id, title, amount_minor, paid_by,
        category, shares, anchor_day, next_on, created_by, split_method, split_values)
    values (p_household_id, p_account_id, trim(p_title), p_amount_minor, p_paid_by, p_category,
        p_shares, v_day, v_next, auth.uid(), p_split_method, p_split_values)
    returning id into v_bill_id;
    update public.expenses set recurring_rule_id = v_bill_id where id = p_id;
    return p_id;
end;
$$;

create function public.save_expense_and_set_repeat(p_id uuid, p_household_id uuid, p_account_id uuid,
    p_title text, p_amount_minor bigint, p_paid_by uuid, p_category text, p_occurred_on date,
    p_repeats boolean, p_shares jsonb, p_version bigint, p_split_method text, p_split_values jsonb,
    p_original_currency text default null, p_original_amount_minor bigint default null,
    p_exchange_rate numeric default null)
returns uuid language sql security invoker set search_path = '' as $$
    select loom_private.save_expense_and_set_repeat(p_id, p_household_id, p_account_id, p_title,
        p_amount_minor, p_paid_by, p_category, p_occurred_on, p_repeats, p_shares, p_version,
        p_split_method, p_split_values, p_original_currency, p_original_amount_minor,
        p_exchange_rate);
$$;

revoke all on function
    loom_private.next_day_after(date, integer),
    loom_private.save_expense_and_set_repeat(uuid, uuid, uuid, text, bigint, uuid, text, date, boolean, jsonb, bigint, text, jsonb, text, bigint, numeric),
    public.save_expense_and_set_repeat(uuid, uuid, uuid, text, bigint, uuid, text, date, boolean, jsonb, bigint, text, jsonb, text, bigint, numeric)
    from public, anon, service_role;
grant execute on function
    loom_private.save_expense_and_set_repeat(uuid, uuid, uuid, text, bigint, uuid, text, date, boolean, jsonb, bigint, text, jsonb, text, bigint, numeric),
    public.save_expense_and_set_repeat(uuid, uuid, uuid, text, bigint, uuid, text, date, boolean, jsonb, bigint, text, jsonb, text, bigint, numeric)
    to authenticated;

-- An expense stays in the household's recent activity when it starts to repeat.
create or replace function loom_private.household_activity(p_household_id uuid) returns jsonb
language plpgsql stable security definer set search_path = '' as $$
declare zone text := (select time_zone from public.households where id = p_household_id);
begin
    if auth.uid() is null or not loom_private.is_member(p_household_id) then
        raise exception 'notes.access_denied';
    end if;
    -- What anyone at home could already see on the other tabs, put in order. Wishlists are never
    -- part of it: they keep secrets.
    return coalesce((select jsonb_agg(to_jsonb(recent) order by recent.happened_at desc) from (
        select * from (
            (select 'expense' as kind, e.created_by as actor_id, null::uuid as target_id,
                e.title as subject, e.amount_minor, a.currency, 1::bigint as count,
                e.created_at as happened_at
            from public.expenses e join public.expense_accounts a on a.id = e.account_id
            where e.household_id = p_household_id and e.voided_at is null
                -- Not what a bill adds by itself. One that was made into a bill later was somebody's.
                and (e.recurring_rule_id is null or exists (select 1
                    from public.recurring_expenses b
                    where b.id = e.recurring_rule_id and b.created_at > e.created_at))
            order by e.created_at desc limit 50)
            union all
            (select 'payment', s.from_user, s.to_user, '', s.amount_minor, a.currency, 1,
                s.created_at
            from public.settlements s join public.expense_accounts a on a.id = s.account_id
            where s.household_id = p_household_id and s.voided_at is null
            order by s.created_at desc limit 50)
            union all
            (select 'chore', c.user_id, null, t.title, null, null, 1, c.completed_at
            from public.task_completions c join public.tasks t on t.id = c.task_id
            where c.household_id = p_household_id
            order by c.completed_at desc limit 50)
            union all
            -- A shop is typed in one go, so a day's items from one person are one line.
            (select 'shopping', i.created_by, null, min(i.name), null, null, count(*),
                max(i.created_at)
            from public.shopping_items i
            where i.household_id = p_household_id and not i.removed
            group by i.created_by, (i.created_at at time zone zone)::date
            order by max(i.created_at) desc limit 50)
            union all
            (select 'savings', s.member_id, null, g.name, s.amount_minor, h.currency, 1,
                s.created_at
            from public.savings_entries s join public.savings_goals g on g.id = s.goal_id
            join public.households h on h.id = s.household_id
            where s.household_id = p_household_id
            order by s.created_at desc limit 50)
            union all
            (select 'joined', m.user_id, null, '', null, null, 1, m.joined_at
            from public.household_members m join public.households h on h.id = m.household_id
            where m.household_id = p_household_id and m.active
                and m.joined_at > h.created_at + interval '1 minute'
            order by m.joined_at desc limit 50)
        ) everything
        where everything.happened_at > now() - interval '60 days'
            -- Guests are not at home, so a payment with one of them is left to Money.
            and exists (select 1 from public.household_members m
                where m.household_id = p_household_id and m.user_id = everything.actor_id)
            and (everything.target_id is null or exists (select 1 from public.household_members m
                where m.household_id = p_household_id and m.user_id = everything.target_id))
        order by everything.happened_at desc limit 50
    ) recent), '[]');
end;
$$;

commit;
