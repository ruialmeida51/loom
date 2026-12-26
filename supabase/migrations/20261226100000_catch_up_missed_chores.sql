begin;

set local lock_timeout = '10s';

-- When a repeating chore is due once it is done on p_today: the first of its own dates after both
-- p_due and p_today, at the same time on the household's clock. A chore missed for days or years
-- catches up in one tick. Worked out from p_due, so there is no step to take for each missed date.
create function loom_private.next_task_due(
    p_due timestamptz, p_zone text, p_recurrence text, p_months smallint, p_day smallint, p_today date
) returns timestamptz language plpgsql stable set search_path = '' as $$
declare
    v_local timestamp := p_due at time zone p_zone;
    v_month date := date_trunc('month', v_local)::date;
    v_days integer := case when p_recurrence = 'weekly' then 7 else 1 end;
    v_day integer := extract(day from v_local);
    v_steps integer;
    v_next date;
begin
    if p_months is null then
        v_steps := greatest((p_today - v_local::date) / v_days, 0) + 1;
        return (v_local + make_interval(days => v_steps * v_days)) at time zone p_zone;
    end if;
    -- The remembered day only counts while the due date still follows from it: an older app may
    -- have moved the date without it.
    if p_day > v_day and v_day = extract(day from v_month + interval '1 month' - interval '1 day') then
        v_day := p_day;
    end if;
    v_steps := greatest(((extract(year from p_today) - extract(year from v_month)) * 12
        + extract(month from p_today) - extract(month from v_month))::integer / p_months, 1);
    -- The date in today's own month may be over or still to come.
    for v_try in v_steps..v_steps + 1 loop
        v_next := v_month + make_interval(months => v_try * p_months);
        v_next := v_next + least(v_day,
            extract(day from v_next + interval '1 month' - interval '1 day')::integer) - 1;
        exit when v_next > p_today;
    end loop;
    return (v_next + v_local::time) at time zone p_zone;
end;
$$;
revoke all on function loom_private.next_task_due(timestamptz, text, text, smallint, smallint, date)
    from public, anon, authenticated;

-- Answers whether it applied: a chore somebody moved, or a repeating one they ticked, is left as it is.
-- Apps up to 4.0.35 call complete_task, which goes on answering nothing.
create or replace function loom_private.set_task_completed(p_task_id uuid, p_completed boolean, p_expected_due_at timestamptz)
returns boolean language plpgsql security definer set search_path = '' as $$
declare v_task public.tasks; v_zone text;
begin
    select * into v_task from public.tasks where id = p_task_id for update;
    if auth.uid() is null or not found or not loom_private.is_member(v_task.household_id) then
        raise exception 'Task access denied.';
    end if;
    -- A stale completion cannot advance another occurrence, including a task that gained a date. It did
    -- apply if this person ticked that date before: the answer was lost and they ask again.
    if v_task.due_at is distinct from p_expected_due_at then
        return p_completed and exists (select 1 from public.task_completions done
            where done.task_id = p_task_id and done.user_id = auth.uid()
                and done.due_at is not distinct from p_expected_due_at);
    end if;
    if p_completed and not v_task.completed then
        insert into public.task_completions(task_id, household_id, user_id, assignee_id, due_at)
        values (v_task.id, v_task.household_id, auth.uid(), v_task.assignee_id, v_task.due_at);
    end if;
    if p_completed and not v_task.completed and v_task.recurrence <> 'none' then
        select time_zone into v_zone from public.households where id = v_task.household_id;
        update public.tasks
        set due_at = loom_private.next_task_due(due_at, v_zone, recurrence, repeat_months, repeat_day,
                (now() at time zone v_zone)::date),
            completed = false,
            assignee_id = case when cardinality(rotation) = 0 then assignee_id
                else coalesce(loom_private.next_in_rotation(household_id, rotation, assignee_id), assignee_id) end
        where id = p_task_id;
    else
        -- Reopening takes back that it was done, so What's new does not go on saying so.
        if v_task.completed and not p_completed then
            delete from public.task_completions where id = (
                select done.id from public.task_completions done where done.task_id = p_task_id
                order by done.completed_at desc limit 1);
        end if;
        update public.tasks set completed = p_completed where id = p_task_id;
    end if;
    return true;
end;
$$;
drop function loom_private.next_task_due(timestamptz, text, text, smallint, smallint);

commit;
