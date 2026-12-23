begin;

-- Loom only keeps count: a goal never moves money and never changes who owes whom.
create table public.savings_goals (
    id uuid primary key,
    household_id uuid not null references public.households(id) on delete cascade,
    name text not null check (length(trim(name)) between 1 and 60),
    icon text not null check (icon in ('trip', 'home', 'gift', 'shopping', 'repair')),
    target_minor bigint check (target_minor between 1 and 100000000000),
    target_month date check (extract(day from target_month) = 1),
    remind_monthly boolean not null default false,
    created_by uuid not null references public.profiles(id),
    created_at timestamptz not null default now(),
    version bigint not null default 1,
    unique (id, household_id)
);
create index savings_goals_household_idx on public.savings_goals(household_id, created_at);
create index savings_goals_creator_idx on public.savings_goals(created_by);
-- Money in is positive and money taken out negative, so a goal's total is their sum.
create table public.savings_entries (
    id uuid primary key,
    household_id uuid not null,
    goal_id uuid not null,
    member_id uuid not null references public.profiles(id),
    amount_minor bigint not null
        check (amount_minor <> 0 and amount_minor between -100000000000 and 100000000000),
    note text not null default '' check (length(note) <= 120),
    happened_on date not null,
    created_by uuid not null references public.profiles(id),
    created_at timestamptz not null default now(),
    foreign key (goal_id, household_id)
        references public.savings_goals(id, household_id) on delete cascade
);
create index savings_entries_goal_idx on public.savings_entries(goal_id, happened_on desc);
create index savings_entries_household_idx on public.savings_entries(household_id, created_at desc);
create index savings_entries_member_idx on public.savings_entries(member_id);
create index savings_entries_creator_idx on public.savings_entries(created_by);
-- Someone's promise to add the same amount on the 1st of every month.
create table public.savings_schedules (
    id uuid primary key default gen_random_uuid(),
    household_id uuid not null,
    goal_id uuid not null,
    member_id uuid not null references public.profiles(id),
    amount_minor bigint not null check (amount_minor between 1 and 100000000000),
    next_on date not null check (extract(day from next_on) = 1),
    -- The entry that turned it on, so correcting that entry can turn it off again.
    started_by uuid,
    unique (goal_id, member_id),
    foreign key (goal_id, household_id)
        references public.savings_goals(id, household_id) on delete cascade
);
create index savings_schedules_due_idx on public.savings_schedules(next_on);
create index savings_schedules_household_idx on public.savings_schedules(household_id);
create index savings_schedules_member_idx on public.savings_schedules(member_id);
alter table public.savings_goals enable row level security;
revoke all on public.savings_goals from public, anon, authenticated;
grant all on public.savings_goals to service_role;
grant select on public.savings_goals to authenticated;
create policy savings_goals_read on public.savings_goals for select to authenticated using(loom_private.is_member(household_id));
alter table public.savings_entries enable row level security;
revoke all on public.savings_entries from public, anon, authenticated;
grant all on public.savings_entries to service_role;
grant select on public.savings_entries to authenticated;
create policy savings_entries_read on public.savings_entries for select to authenticated using(loom_private.is_member(household_id));
alter table public.savings_schedules enable row level security;
revoke all on public.savings_schedules from public, anon, authenticated;
grant all on public.savings_schedules to service_role;
grant select on public.savings_schedules to authenticated;
create policy savings_schedules_read on public.savings_schedules for select to authenticated using(loom_private.is_member(household_id));

-- Monthly saving stops when someone leaves. Coming back does not book the months in between.
create function loom_private.stop_saving_on_leaving() returns trigger
language plpgsql security definer set search_path = '' as $$
begin
    delete from public.savings_schedules
    where household_id = new.household_id and member_id = new.user_id;
    return new;
end;
$$;
create trigger household_members_stop_saving after update of active on public.household_members
    for each row when (old.active and not new.active)
    execute function loom_private.stop_saving_on_leaving();
revoke all on function loom_private.stop_saving_on_leaving() from public, anon, authenticated;

create function loom_private.save_savings_goal(
    p_household_id uuid,
    p_id uuid,
    p_version bigint,
    p_name text,
    p_icon text,
    p_target_minor bigint,
    p_target_month date,
    p_remind_monthly boolean
) returns void
language plpgsql security definer set search_path = '' as $$
begin
    if auth.uid() is null or not loom_private.is_member(p_household_id) then
        raise exception 'savings.access_denied';
    end if;
    if p_version = 0 then
        if (select count(*) from public.savings_goals where household_id = p_household_id) >= 50 then
            raise exception 'savings.too_many';
        end if;
        insert into public.savings_goals(id, household_id, name, icon, target_minor, target_month,
            remind_monthly, created_by)
        values (p_id, p_household_id, trim(p_name), p_icon, p_target_minor, p_target_month,
            p_remind_monthly, auth.uid())
        -- Asking again after a lost reply is the same goal.
        on conflict (id) do update set name = excluded.name, icon = excluded.icon,
            target_minor = excluded.target_minor, target_month = excluded.target_month,
            remind_monthly = excluded.remind_monthly
        where savings_goals.household_id = p_household_id
            and savings_goals.created_by = auth.uid() and savings_goals.version = 1;
        if not found then raise exception 'savings.changed'; end if;
        return;
    end if;
    update public.savings_goals set name = trim(p_name), icon = p_icon,
        target_minor = p_target_minor, target_month = p_target_month,
        remind_monthly = p_remind_monthly, version = version + 1
    where id = p_id and household_id = p_household_id and version = p_version;
    if not found then raise exception 'savings.changed'; end if;
end;
$$;
create function public.save_savings_goal(
    p_household_id uuid,
    p_id uuid,
    p_version bigint,
    p_name text,
    p_icon text,
    p_target_minor bigint,
    p_target_month date,
    p_remind_monthly boolean
) returns void
language sql security invoker set search_path = '' as $$
    select loom_private.save_savings_goal(p_household_id, p_id, p_version, p_name, p_icon, p_target_minor, p_target_month, p_remind_monthly);
$$;

create function loom_private.delete_savings_goal(p_household_id uuid, p_id uuid, p_version bigint) returns void
language plpgsql security definer set search_path = '' as $$
begin
    if auth.uid() is null or not loom_private.is_member(p_household_id) then
        raise exception 'savings.access_denied';
    end if;
    delete from public.savings_goals
    where id = p_id and household_id = p_household_id and version = p_version;
    if not found then raise exception 'savings.changed'; end if;
end;
$$;
create function public.delete_savings_goal(p_household_id uuid, p_id uuid, p_version bigint) returns void
language sql security invoker set search_path = '' as $$
    select loom_private.delete_savings_goal(p_household_id, p_id, p_version);
$$;

create function loom_private.add_savings_entry(
    p_household_id uuid,
    p_goal_id uuid,
    p_id uuid,
    p_member_id uuid,
    p_amount_minor bigint,
    p_note text,
    p_happened_on date,
    p_monthly boolean
) returns void
language plpgsql security definer set search_path = '' as $$
begin
    if auth.uid() is null or not loom_private.is_member(p_household_id) then
        raise exception 'savings.access_denied';
    end if;
    -- One at a time per goal, so two people cannot take out the same money.
    perform 1 from public.savings_goals
    where id = p_goal_id and household_id = p_household_id for update;
    if not found then raise exception 'savings.not_found'; end if;
    if not exists (select 1 from public.household_members
        where household_id = p_household_id and user_id = p_member_id and active) then
        raise exception 'savings.not_a_member';
    end if;
    if p_amount_minor + coalesce((select sum(amount_minor) from public.savings_entries
        where goal_id = p_goal_id and id <> p_id), 0) < 0 then
        raise exception 'savings.not_enough';
    end if;
    insert into public.savings_entries(id, household_id, goal_id, member_id, amount_minor, note,
        happened_on, created_by)
    values (p_id, p_household_id, p_goal_id, p_member_id, p_amount_minor, trim(p_note),
        p_happened_on, auth.uid())
    -- Asking again after a lost reply is the same entry, with whatever was corrected since.
    on conflict (id) do update set member_id = excluded.member_id,
        amount_minor = excluded.amount_minor, note = excluded.note,
        happened_on = excluded.happened_on
    where savings_entries.goal_id = p_goal_id and savings_entries.created_by = auth.uid();
    if not found then raise exception 'savings.changed'; end if;
    if p_monthly then
        perform loom_private.set_savings_schedule(p_household_id, p_goal_id, p_amount_minor);
        update public.savings_schedules set started_by = p_id
        where goal_id = p_goal_id and member_id = auth.uid();
    else
        delete from public.savings_schedules
        where goal_id = p_goal_id and member_id = auth.uid() and started_by = p_id;
    end if;
end;
$$;
create function public.add_savings_entry(
    p_household_id uuid,
    p_goal_id uuid,
    p_id uuid,
    p_member_id uuid,
    p_amount_minor bigint,
    p_note text,
    p_happened_on date,
    p_monthly boolean
) returns void
language sql security invoker set search_path = '' as $$
    select loom_private.add_savings_entry(p_household_id, p_goal_id, p_id, p_member_id, p_amount_minor, p_note, p_happened_on, p_monthly);
$$;

create function loom_private.delete_savings_entry(p_household_id uuid, p_id uuid) returns void
language plpgsql security definer set search_path = '' as $$
declare entry record;
begin
    if auth.uid() is null or not loom_private.is_member(p_household_id) then
        raise exception 'savings.access_denied';
    end if;
    select goal_id, amount_minor into entry from public.savings_entries
    where id = p_id and household_id = p_household_id;
    if not found then return; end if;
    perform 1 from public.savings_goals where id = entry.goal_id for update;
    if (select sum(amount_minor) from public.savings_entries where goal_id = entry.goal_id)
        - entry.amount_minor < 0 then
        raise exception 'savings.not_enough';
    end if;
    delete from public.savings_entries where id = p_id;
end;
$$;
create function public.delete_savings_entry(p_household_id uuid, p_id uuid) returns void
language sql security invoker set search_path = '' as $$
    select loom_private.delete_savings_entry(p_household_id, p_id);
$$;

create function loom_private.set_savings_schedule(p_household_id uuid, p_goal_id uuid, p_amount_minor bigint) returns void
language plpgsql security definer set search_path = '' as $$
declare zone text;
begin
    if auth.uid() is null or not loom_private.is_member(p_household_id) then
        raise exception 'savings.access_denied';
    end if;
    -- Only ever your own: nobody can promise somebody else's money.
    if p_amount_minor is null then
        delete from public.savings_schedules
        where goal_id = p_goal_id and household_id = p_household_id and member_id = auth.uid();
        return;
    end if;
    select time_zone into zone from public.households where id = p_household_id;
    insert into public.savings_schedules(household_id, goal_id, member_id, amount_minor, next_on)
    select p_household_id, goal.id, auth.uid(), p_amount_minor,
        (date_trunc('month', now() at time zone zone) + interval '1 month')::date
    from public.savings_goals goal where goal.id = p_goal_id and goal.household_id = p_household_id
    on conflict (goal_id, member_id) do update set amount_minor = excluded.amount_minor;
    if not found then raise exception 'savings.not_found'; end if;
end;
$$;
create function public.stop_savings_schedule(p_household_id uuid, p_goal_id uuid) returns void
language sql security invoker set search_path = '' as $$
    select loom_private.set_savings_schedule(p_household_id, p_goal_id, null);
$$;

revoke all on function loom_private.save_savings_goal(uuid, uuid, bigint, text, text, bigint, date, boolean), public.save_savings_goal(uuid, uuid, bigint, text, text, bigint, date, boolean),
    loom_private.delete_savings_goal(uuid, uuid, bigint), public.delete_savings_goal(uuid, uuid, bigint),
    loom_private.add_savings_entry(uuid, uuid, uuid, uuid, bigint, text, date, boolean), public.add_savings_entry(uuid, uuid, uuid, uuid, bigint, text, date, boolean),
    loom_private.delete_savings_entry(uuid, uuid), public.delete_savings_entry(uuid, uuid),
    loom_private.set_savings_schedule(uuid, uuid, bigint), public.stop_savings_schedule(uuid, uuid)
    from public, anon, authenticated;
grant execute on function loom_private.save_savings_goal(uuid, uuid, bigint, text, text, bigint, date, boolean), public.save_savings_goal(uuid, uuid, bigint, text, text, bigint, date, boolean),
    loom_private.delete_savings_goal(uuid, uuid, bigint), public.delete_savings_goal(uuid, uuid, bigint),
    loom_private.add_savings_entry(uuid, uuid, uuid, uuid, bigint, text, date, boolean), public.add_savings_entry(uuid, uuid, uuid, uuid, bigint, text, date, boolean),
    loom_private.delete_savings_entry(uuid, uuid), public.delete_savings_entry(uuid, uuid),
    loom_private.set_savings_schedule(uuid, uuid, bigint), public.stop_savings_schedule(uuid, uuid)
    to authenticated, service_role;

commit;
