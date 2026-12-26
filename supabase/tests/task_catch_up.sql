begin;
-- Each row, on one line: what it shows, the due date, the zone, recurrence, repeat_months, repeat_day,
-- the day it is done, and the date it moves to. The app's NextDueCasesTest reads these same rows.
create temporary table next_due_cases(
    name text, due timestamptz, zone text, recurrence text, months smallint, day smallint, today date, expected timestamptz
);
insert into next_due_cases values
    ('Daily, on its day', '2026-12-22T09:00:00Z', 'Europe/Lisbon', 'daily', null, null, '2026-12-22', '2026-12-23T09:00:00Z'),
    ('Daily, done early', '2026-12-22T09:00:00Z', 'Europe/Lisbon', 'daily', null, null, '2026-12-20', '2026-12-23T09:00:00Z'),
    ('Daily, one day late', '2026-12-22T09:00:00Z', 'Europe/Lisbon', 'daily', null, null, '2026-12-23', '2026-12-24T09:00:00Z'),
    ('Daily, five days late', '2026-12-22T09:00:00Z', 'Europe/Lisbon', 'daily', null, null, '2026-12-27', '2026-12-28T09:00:00Z'),
    ('Daily, forgotten for years', '1998-12-22T09:00:00Z', 'Europe/Lisbon', 'daily', null, null, '2026-12-22', '2026-12-23T09:00:00Z'),
    ('Daily, into summer time', '2026-03-28T09:00:00Z', 'Europe/Lisbon', 'daily', null, null, '2026-03-28', '2026-03-29T08:00:00Z'),
    ('Daily, late across summer time', '2026-03-26T09:00:00Z', 'Europe/Lisbon', 'daily', null, null, '2026-03-30', '2026-03-31T08:00:00Z'),
    ('Daily, late across winter time', '2026-10-23T08:00:00Z', 'Europe/Lisbon', 'daily', null, null, '2026-10-25', '2026-10-26T09:00:00Z'),
    ('Daily, at an hour that day skips', '2026-03-26T01:30:00Z', 'Europe/Lisbon', 'daily', null, null, '2026-03-28', '2026-03-29T01:30:00Z'),
    ('Daily, already tomorrow at home', '2026-12-22T11:30:00Z', 'Pacific/Auckland', 'daily', null, null, '2026-12-24', '2026-12-24T11:30:00Z'),
    ('Weekly, on its day', '2026-12-22T09:00:00Z', 'Europe/Lisbon', 'weekly', null, null, '2026-12-22', '2026-12-29T09:00:00Z'),
    ('Weekly, done early', '2026-12-22T09:00:00Z', 'Europe/Lisbon', 'weekly', null, null, '2026-12-10', '2026-12-29T09:00:00Z'),
    ('Weekly, three days late', '2026-12-22T09:00:00Z', 'Europe/Lisbon', 'weekly', null, null, '2026-12-25', '2026-12-29T09:00:00Z'),
    ('Weekly, late on its own weekday', '2026-12-08T09:00:00Z', 'Europe/Lisbon', 'weekly', null, null, '2026-12-22', '2026-12-29T09:00:00Z'),
    ('Weekly, keeps its weekday', '2026-12-08T09:00:00Z', 'Europe/Lisbon', 'weekly', null, null, '2026-12-28', '2026-12-29T09:00:00Z'),
    ('Monthly, a short month uses its last day', '2026-01-31T09:00:00Z', 'Europe/Lisbon', 'weekly', 1, 31, '2026-01-31', '2026-02-28T09:00:00Z'),
    ('Monthly, the 31st comes back', '2026-02-28T09:00:00Z', 'Europe/Lisbon', 'weekly', 1, 31, '2026-02-28', '2026-03-31T08:00:00Z'),
    ('Monthly, done early', '2026-03-31T08:00:00Z', 'Europe/Lisbon', 'weekly', 1, 31, '2026-02-10', '2026-04-30T08:00:00Z'),
    ('Monthly, late through a short month', '2026-01-31T09:00:00Z', 'Europe/Lisbon', 'weekly', 1, 31, '2026-03-05', '2026-03-31T08:00:00Z'),
    ('Monthly, late on a last day', '2026-01-31T09:00:00Z', 'Europe/Lisbon', 'weekly', 1, 31, '2026-02-28', '2026-03-31T08:00:00Z'),
    ('Monthly, late from a short month', '2026-02-28T09:00:00Z', 'Europe/Lisbon', 'weekly', 1, 31, '2026-05-02', '2026-05-31T08:00:00Z'),
    ('Monthly, its day this month is over', '2026-10-10T08:00:00Z', 'Europe/Lisbon', 'weekly', 1, 10, '2026-12-22', '2027-01-10T09:00:00Z'),
    ('Monthly, a day that every month has', '2026-02-28T09:00:00Z', 'Europe/Lisbon', 'weekly', 1, 28, '2026-02-28', '2026-03-28T09:00:00Z'),
    ('Monthly, a moved date wins over a stale day', '2026-04-10T09:00:00Z', 'Europe/Lisbon', 'weekly', 1, 31, '2026-04-10', '2026-05-10T09:00:00Z'),
    ('Monthly, forgotten for years', '1998-01-31T09:00:00Z', 'Europe/Lisbon', 'weekly', 1, 31, '2026-12-22', '2026-12-31T09:00:00Z'),
    ('Yearly, a leap day has somewhere to go', '2028-02-29T09:00:00Z', 'Europe/Lisbon', 'weekly', 12, 29, '2028-02-29', '2029-02-28T09:00:00Z'),
    ('Yearly, the leap day comes back', '2028-02-29T09:00:00Z', 'Europe/Lisbon', 'weekly', 12, 29, '2031-06-01', '2032-02-29T09:00:00Z'),
    ('Yearly, late before this year''s day', '2024-06-15T08:00:00Z', 'Europe/Lisbon', 'weekly', 12, 15, '2026-03-01', '2026-06-15T08:00:00Z'),
    ('Yearly, late after this year''s day', '2024-06-15T08:00:00Z', 'Europe/Lisbon', 'weekly', 12, 15, '2026-06-15', '2027-06-15T08:00:00Z');
do $$
declare failed text;
begin
    select string_agg(name || ': ' || actual, '; ') into failed from (
        select name, expected, loom_private.next_task_due(due, zone, recurrence, months, day, today) actual from next_due_cases
    ) answers where actual is distinct from expected;
    assert failed is null, failed;
end $$;

-- A daily chore missed for five days, shared by two people.
insert into auth.users(id, email) values
    ('00000000-0000-4000-8000-00000000fc01', 'catching-up@example.test'),
    ('00000000-0000-4000-8000-00000000fc02', 'catching-up-housemate@example.test');
set role authenticated;
set request.jwt.claim.sub = '00000000-0000-4000-8000-00000000fc01';
do $$
declare
    home uuid := public.create_household('Catching up', 'EUR', 'Europe/Lisbon');
    dishes uuid := '00000000-0000-4000-8000-00000000fc10';
    old_app uuid := gen_random_uuid();
    today date := (now() at time zone 'Europe/Lisbon')::date;
    missed timestamptz := (today - 5 + time '09:00') at time zone 'Europe/Lisbon';
    tomorrow timestamptz := (today + 1 + time '09:00') at time zone 'Europe/Lisbon';
    ana uuid := auth.uid();
    ben uuid := '00000000-0000-4000-8000-00000000fc02';
    invite text := public.create_household_invite(home);
begin
    perform set_config('request.jwt.claim.sub', ben::text, true);
    perform public.redeem_household_invitation(invite);
    perform set_config('request.jwt.claim.sub', ana::text, true);
    insert into public.tasks(id, household_id, title, due_at, recurrence, notification_enabled, created_by, assignee_id, rotation) values
        (dishes, home, 'Dishes', missed, 'daily', true, ana, ana, array[ana, ben]),
        (old_app, home, 'Plants', missed, 'daily', true, ana, ana, array[ana, ben]);

    assert public.set_task_completed(dishes, true, missed), 'One tick applies';
    assert (select due_at = tomorrow and assignee_id = ben and not completed from public.tasks where id = dishes),
        'It is due tomorrow, and the turn passed once';
    assert (select array_agg(due_at) from public.task_completions where task_id = dishes) = array[missed], 'It was done once';

    assert public.set_task_completed(dishes, true, missed), 'Asking again after a lost answer: it did apply';
    perform set_config('request.jwt.claim.sub', ben::text, true);
    assert not public.set_task_completed(dishes, true, missed), 'The other person is told it did not apply';
    assert not public.set_task_completed(dishes, true, missed + interval '1 day'), 'Nor does a skipped date';
    perform set_config('request.jwt.claim.sub', ana::text, true);
    assert public.set_task_completed(dishes, false, tomorrow), 'There is nothing to reopen';
    assert (select due_at = tomorrow and assignee_id = ben from public.tasks where id = dishes), 'None of that moved it';
    assert (select count(*) from public.task_completions where task_id = dishes) = 1;

    -- Apps up to 4.0.35 may call the old function, and read the date back.
    perform public.complete_task(old_app, true, missed);
    assert (select due_at = tomorrow and assignee_id = ben from public.tasks where id = old_app), 'Older apps catch up too';
end $$;
reset role;
select loom_private.queue_due_work();
do $$ begin
    assert not exists (select 1 from public.notifications n join public.tasks t on n.data->>'reminder_id' = t.id::text
        where t.household_id = (select household_id from public.tasks where id = '00000000-0000-4000-8000-00000000fc10')),
        'No reminder is sent for the dates that were skipped';
    assert has_function_privilege('authenticated', 'public.set_task_completed(uuid,boolean,timestamptz)', 'execute');
    assert not has_function_privilege('anon', 'loom_private.set_task_completed(uuid,boolean,timestamptz)', 'execute');
    assert not has_function_privilege('authenticated', 'loom_private.next_task_due(timestamptz,text,text,smallint,smallint,date)', 'execute');
end $$;
rollback;
