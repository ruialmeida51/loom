begin;
do $$begin
    assert loom_private.next_task_due('2026-01-31T09:00:00Z','Europe/Lisbon','weekly',1::smallint,31::smallint)='2026-02-28T09:00:00Z','A short month uses its last day';
    assert loom_private.next_task_due('2026-02-28T09:00:00Z','Europe/Lisbon','weekly',1::smallint,31::smallint)='2026-03-31T08:00:00Z','The 31st comes back, at the same wall-clock time';
    assert loom_private.next_task_due('2026-02-28T09:00:00Z','Europe/Lisbon','weekly',1::smallint,28::smallint)='2026-03-28T09:00:00Z','A chore set for the 28th stays on the 28th';
    assert loom_private.next_task_due('2026-04-10T09:00:00Z','Europe/Lisbon','weekly',1::smallint,31::smallint)='2026-05-10T09:00:00Z','A date moved by an older app wins over a stale day';
    assert loom_private.next_task_due('2028-02-29T09:00:00Z','Europe/Lisbon','weekly',12::smallint,29::smallint)='2029-02-28T09:00:00Z','Leap days have somewhere to go';
    assert loom_private.next_task_due('2026-12-22T09:00:00Z','Europe/Lisbon','weekly',null,null)='2026-12-29T09:00:00Z','Weekly is unchanged';
    assert loom_private.next_task_due('2026-12-22T09:00:00Z','Europe/Lisbon','daily',null,null)='2026-12-23T09:00:00Z','Daily is unchanged';
end;$$;

insert into auth.users(id,email) values('00000000-0000-4000-8000-000000009001','months@example.test');
set role authenticated;
set request.jwt.claim.sub='00000000-0000-4000-8000-000000009001';
select set_config('loom.test.months_home',public.create_household('Months test','EUR','Europe/Lisbon')::text,true);
insert into public.tasks(id,household_id,title,due_at,recurrence,repeat_months,repeat_day,notification_enabled,created_by) values
('00000000-0000-4000-8000-000000009011',current_setting('loom.test.months_home')::uuid,'Clean the filters','2026-01-31T09:00:00Z','weekly',1,31,false,auth.uid());
select public.complete_task('00000000-0000-4000-8000-000000009011',true,'2026-01-31T09:00:00Z');
do $$begin
    assert (select due_at='2026-02-28T09:00:00Z'::timestamptz and not completed and repeat_day=31 from public.tasks where id='00000000-0000-4000-8000-000000009011'),'Completing moves a monthly chore on by a month';
end;$$;
-- An app from before monthly chores renames one, then makes it daily.
update public.tasks set title='Filters',recurrence='weekly' where id='00000000-0000-4000-8000-000000009011';
do $$begin
    assert (select repeat_months=1 from public.tasks where id='00000000-0000-4000-8000-000000009011'),'An older app keeps a monthly chore monthly';
end;$$;
update public.tasks set recurrence='daily' where id='00000000-0000-4000-8000-000000009011';
do $$begin
    assert (select repeat_months is null and repeat_day is null from public.tasks where id='00000000-0000-4000-8000-000000009011'),'An older app can still change how often it repeats';
end;$$;
reset role;
do $$begin
    assert not has_function_privilege('authenticated','loom_private.next_task_due(timestamptz,text,text,smallint,smallint)','execute'),'The date helper stays private';
end;$$;
rollback;
