begin;
insert into auth.users(id,email) values('00000000-0000-4000-8000-000000009001','months@example.test');
set role authenticated;
set request.jwt.claim.sub='00000000-0000-4000-8000-000000009001';
select set_config('loom.test.months_home',public.create_household('Months test','EUR','Europe/Lisbon')::text,true);
insert into public.tasks(id,household_id,title,due_at,recurrence,repeat_months,repeat_day,notification_enabled,created_by) values
('00000000-0000-4000-8000-000000009011',current_setting('loom.test.months_home')::uuid,'Clean the filters','2099-01-31T09:00:00Z','weekly',1,31,false,auth.uid());
select public.complete_task('00000000-0000-4000-8000-000000009011',true,'2099-01-31T09:00:00Z');
do $$begin
    assert (select due_at='2099-02-28T09:00:00Z'::timestamptz and not completed and repeat_day=31 from public.tasks where id='00000000-0000-4000-8000-000000009011'),'Completing moves a monthly chore on by a month';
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
    assert not has_function_privilege('authenticated','loom_private.next_task_due(timestamptz,text,text,smallint,smallint,date)','execute'),'The date helper stays private';
end;$$;
rollback;
