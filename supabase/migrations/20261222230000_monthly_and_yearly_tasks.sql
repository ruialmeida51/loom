begin;

-- Chores can repeat every month or year. Installed apps only know none, daily and weekly and fail
-- on anything else, so a monthly chore keeps recurrence = 'weekly' for them and says what it really
-- is in repeat_months. repeat_day remembers the 31st through shorter months.
alter table public.tasks add column repeat_months smallint
    check (repeat_months in (1, 12));
alter table public.tasks add column repeat_day smallint
    check (repeat_day between 1 and 31);

-- An older app that changes how often a chore repeats only writes recurrence.
create function loom_private.clear_task_months() returns trigger
language plpgsql security definer set search_path = '' as $$
begin
    if new.recurrence <> 'weekly' then
        new.repeat_months := null;
    end if;
    if new.repeat_months is null then
        new.repeat_day := null;
    end if;
    return new;
end;
$$;
revoke all on function loom_private.clear_task_months() from public, anon, authenticated;
create trigger tasks_months before insert or update of recurrence, repeat_months, repeat_day
    on public.tasks for each row execute function loom_private.clear_task_months();

-- When a repeating chore is due after p_due, at the same time on the household's clock.
create function loom_private.next_task_due(
    p_due timestamptz, p_zone text, p_recurrence text, p_months smallint, p_day smallint
) returns timestamptz language plpgsql stable security definer set search_path = '' as $$
declare v_local timestamp := p_due at time zone p_zone; v_next timestamp; v_day integer;
begin
    if p_months is null then
        return (v_local + case when p_recurrence = 'weekly' then interval '7 days'
            else interval '1 day' end) at time zone p_zone;
    end if;
    v_next := v_local + make_interval(months => p_months);
    -- The remembered day only counts while the due date still follows from it: an older app may
    -- have moved the date without it.
    v_day := extract(day from v_local);
    if p_day > v_day and v_day = extract(day from date_trunc('month', v_local)
            + interval '1 month' - interval '1 day') then
        v_day := p_day;
    end if;
    v_day := least(v_day, extract(day from date_trunc('month', v_next)
        + interval '1 month' - interval '1 day')::integer);
    return (date_trunc('month', v_next) + make_interval(days => v_day - 1) + v_local::time)
        at time zone p_zone;
end;
$$;
revoke all on function loom_private.next_task_due(timestamptz, text, text, smallint, smallint)
    from public, anon, authenticated;

create or replace function loom_private.complete_task(
    p_task_id uuid, p_completed boolean, p_expected_due_at timestamptz
) returns void language plpgsql security definer set search_path = '' as $$
declare v_task public.tasks; v_zone text;
begin
    select * into v_task from public.tasks where id = p_task_id for update;
    if auth.uid() is null or not found or not loom_private.is_member(v_task.household_id) then
        raise exception 'Task access denied.';
    end if;
    -- A stale completion cannot advance another occurrence, including a task that gained a date.
    if v_task.due_at is distinct from p_expected_due_at then return; end if;
    if p_completed and not v_task.completed then
        insert into public.task_completions(task_id, household_id, user_id, assignee_id, due_at)
        values (v_task.id, v_task.household_id, auth.uid(), v_task.assignee_id, v_task.due_at);
    end if;
    if p_completed and not v_task.completed and v_task.recurrence <> 'none' then
        select time_zone into v_zone from public.households where id = v_task.household_id;
        update public.tasks
        set due_at = loom_private.next_task_due(due_at, v_zone, recurrence, repeat_months, repeat_day),
            completed = false,
            assignee_id = case when cardinality(rotation) = 0 then assignee_id
                else coalesce(loom_private.next_in_rotation(household_id, rotation, assignee_id), assignee_id) end
        where id = p_task_id;
    else
        update public.tasks set completed = p_completed where id = p_task_id;
    end if;
end;
$$;

commit;
