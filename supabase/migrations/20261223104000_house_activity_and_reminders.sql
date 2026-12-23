begin;



create function loom_private.household_activity(p_household_id uuid) returns jsonb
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
                and e.recurring_rule_id is null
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
create function public.household_activity(p_household_id uuid) returns jsonb
language sql stable security invoker set search_path = '' as $$
    select loom_private.household_activity(p_household_id);
$$;

revoke all on function loom_private.household_activity(uuid), public.household_activity(uuid)
    from public, anon, authenticated;
grant execute on function loom_private.household_activity(uuid), public.household_activity(uuid)
    to authenticated, service_role;

-- Savings on the 1st of the month, and birthdays. Texts stay vague: they show on a locked phone.
create function loom_private.queue_home_work() returns void
language plpgsql security definer set search_path = '' as $$
declare schedule record;
begin
    for schedule in
        select s.*, g.target_minor, g.target_month,
            (now() at time zone h.time_zone)::date as today
        from public.savings_schedules s
        join public.savings_goals g on g.id = s.goal_id
        join public.households h on h.id = s.household_id
        join public.household_members m on m.household_id = s.household_id
            and m.user_id = s.member_id and m.active
        where s.next_on <= (now() at time zone h.time_zone)::date
        order by s.goal_id, s.member_id
        for update of s, g skip locked
    loop
        while schedule.next_on <= schedule.today loop
            -- Saving stops by itself after the goal's month, or once the goal is reached.
            exit when schedule.next_on > schedule.target_month
                or schedule.target_minor <= (select coalesce(sum(amount_minor), 0)
                    from public.savings_entries where goal_id = schedule.goal_id);
            insert into public.savings_entries(id, household_id, goal_id, member_id, amount_minor,
                happened_on, created_by)
            values (gen_random_uuid(), schedule.household_id, schedule.goal_id, schedule.member_id,
                schedule.amount_minor, schedule.next_on, schedule.member_id);
            schedule.next_on := (schedule.next_on + interval '1 month')::date;
        end loop;
        if schedule.next_on <= schedule.today then
            delete from public.savings_schedules where id = schedule.id;
        else
            update public.savings_schedules set next_on = schedule.next_on where id = schedule.id;
        end if;
    end loop;

    -- From nine in the morning, so nobody's phone buzzes at midnight.
    insert into public.notifications(household_id, user_id, event_key, title, body, data)
    select h.id, m.user_id, 'savings:' || h.id || ':' || local.today, 'A little for your savings',
        'It is the first of the month. One of your goals asked for a reminder.',
        jsonb_build_object('route', 'savings', 'household_id', h.id)
    from public.households h
    cross join lateral (select (now() at time zone h.time_zone)::date as today,
        extract(hour from now() at time zone h.time_zone) as hour) as local
    join public.household_members m on m.household_id = h.id and m.active
    where extract(day from local.today) = 1 and local.hour >= 9 and exists (
        select 1 from public.savings_goals g where g.household_id = h.id and g.remind_monthly
            and (g.target_minor is null or g.target_minor > (select coalesce(sum(e.amount_minor), 0)
                from public.savings_entries e where e.goal_id = g.id)))
    on conflict (user_id, event_key) do nothing;

    insert into public.notifications(household_id, user_id, event_key, title, body, data)
    select h.id, m.user_id, 'birthday:' || p.user_id || ':' || birthday.day || ':' || notice.days,
        'A birthday is coming up', case when notice.days = 14
            then 'Someone at home has a birthday in two weeks.'
            else 'Someone at home has a birthday in three days.' end,
        jsonb_build_object('route', 'wishlists', 'household_id', h.id)
    from public.wishlist_profiles p
    join public.households h on h.id = p.household_id
    join public.household_members person on person.household_id = h.id
        and person.user_id = p.user_id and person.active
    join public.household_members m on m.household_id = h.id and m.user_id <> p.user_id and m.active
    left join public.wishlist_profiles reader on reader.household_id = h.id
        and reader.user_id = m.user_id
    cross join (values (14, 'two_weeks'), (3, 'three_days')) as notice(days, choice)
    cross join lateral (select (now() at time zone h.time_zone)::date + notice.days as day,
        extract(hour from now() at time zone h.time_zone) as hour) as birthday
    where p.birthday_month is not null and birthday.hour >= 9
        and birthday.day = loom_private.birthday_in(extract(year from birthday.day)::integer,
            p.birthday_month, p.birthday_day)
        and coalesce(reader.reminder, 'both') in ('both', notice.choice)
    on conflict (user_id, event_key) do nothing;
end;
$$;
-- The minute job keeps calling queue_due_work, which now does both halves.
alter function loom_private.queue_due_work() rename to queue_ledger_work;
create function loom_private.queue_due_work() returns void
language plpgsql security definer set search_path = '' as $$
begin
    perform loom_private.queue_ledger_work();
    perform loom_private.queue_home_work();
end;
$$;
revoke all on function loom_private.queue_home_work(), loom_private.queue_ledger_work(),
    loom_private.queue_due_work() from public, anon, authenticated;
grant execute on function loom_private.queue_due_work() to service_role;

commit;
