begin;
insert into auth.users(id, email) values
    ('00000000-0000-4000-8000-00000000fd01', 'ticking@example.test'),
    ('00000000-0000-4000-8000-00000000fd02', 'ticking-outsider@example.test'),
    ('00000000-0000-4000-8000-00000000fd03', 'ticking-housemate@example.test');
set role authenticated;
set request.jwt.claim.sub = '00000000-0000-4000-8000-00000000fd01';
do $$
declare
    home uuid := public.create_household('Ticking home', 'EUR', 'UTC');
    bins uuid := gen_random_uuid();
    plants uuid := gen_random_uuid();
    due timestamptz := date_trunc('day', now(), 'UTC') + interval '9 hours';
    ana uuid := auth.uid();
    ben uuid := '00000000-0000-4000-8000-00000000fd03';
    invite text := public.create_household_invite(home);
begin
    perform set_config('request.jwt.claim.sub', ben::text, true);
    perform public.redeem_household_invitation(invite);
    perform set_config('request.jwt.claim.sub', ana::text, true);
    insert into public.tasks(id, household_id, title, due_at, recurrence, notification_enabled, created_by, assignee_id, rotation) values
        (bins, home, 'Bins', null, 'none', false, ana, null, '{}'),
        (plants, home, 'Plants', due, 'weekly', false, ana, ana, array[ana, ben]);

    -- A one-off chore: done, taken back, done.
    assert public.set_task_completed(bins, true), 'It applied';
    assert jsonb_array_length(public.household_activity(home)) = 1, 'What''s new says it is done';
    assert public.set_task_completed(bins, true), 'Already done is what was asked for';
    assert (select count(*) from public.task_completions where task_id = bins) = 1, 'Ticking again counts once';
    assert public.set_task_completed(bins, false);
    assert not (select completed from public.tasks where id = bins);
    assert jsonb_array_length(public.household_activity(home)) = 0, 'What''s new does not say a reopened chore is done';
    assert public.set_task_completed(bins, false), 'Reopening twice is harmless';
    assert public.set_task_completed(bins, true);
    assert (select count(*) from public.task_completions where task_id = bins) = 1, 'Done again is one line, not two';

    -- A repeating one, ticked by two people who saw the same date.
    assert public.set_task_completed(plants, true, due), 'The first tick moves it on';
    assert public.set_task_completed(plants, true, due), 'Asking again after a lost answer: it did apply';
    assert (select assignee_id from public.tasks where id = plants) = ben, 'The turn passed once';
    assert not public.set_task_completed(plants, false, due), 'Nothing was reopened';
    perform set_config('request.jwt.claim.sub', ben::text, true);
    assert not public.set_task_completed(plants, true, due), 'The other person is told it did not apply';
    perform set_config('request.jwt.claim.sub', ana::text, true);
    assert not public.set_task_completed(plants, true, due - interval '7 days'), 'Nor is a date nobody ticked';
    assert (select due_at from public.tasks where id = plants) = due + interval '7 days', 'It moved once';
    assert public.set_task_completed(plants, false, due + interval '7 days');
    assert (select count(*) from public.task_completions where task_id = plants) = 1, 'What was done of a repeating chore stays';

    -- Apps up to 4.0.35.
    perform public.complete_task(plants, true, due);
    assert (select due_at from public.tasks where id = plants) = due + interval '7 days', 'The old call still ignores a stale tick';
    perform public.complete_task(plants, true, due + interval '7 days');
    assert (select due_at from public.tasks where id = plants) = due + interval '14 days', 'The old call still completes';
    assert pg_typeof(public.complete_task(bins, false))::text = 'void', 'The old call still answers nothing';
    assert jsonb_array_length(public.household_activity(home)) = 2, 'And takes back a reopened chore';

    perform set_config('request.jwt.claim.sub', '00000000-0000-4000-8000-00000000fd02', true);
    begin
        perform public.set_task_completed(bins, true);
        raise exception 'An outsider completed a chore';
    exception when raise_exception then if sqlerrm <> 'Task access denied.' then raise; end if; end;
end $$;
reset role;
do $$ begin
    assert not has_function_privilege('anon', 'public.set_task_completed(uuid,boolean,timestamptz)', 'execute');
    assert not has_function_privilege('anon', 'public.save_expense_account_with_icon(uuid,uuid,text,text,uuid[],boolean,bigint,text)', 'execute');
end $$;
rollback;
