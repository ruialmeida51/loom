begin;
insert into auth.users(id, email) values
    ('00000000-0000-4000-8000-00000000f2a1', 'savings-owner@example.test'),
    ('00000000-0000-4000-8000-00000000f2a2', 'savings-member@example.test'),
    ('00000000-0000-4000-8000-00000000f2a3', 'savings-third@example.test'),
    ('00000000-0000-4000-8000-00000000f2a4', 'savings-outsider@example.test');
set role authenticated;
set request.jwt.claim.sub = '00000000-0000-4000-8000-00000000f2a1';
select set_config('loom.test.home', public.create_household('Savings home', 'EUR', 'Europe/Lisbon')::text, true);
select set_config('loom.test.invite', public.create_household_invite(current_setting('loom.test.home')::uuid), true);
set request.jwt.claim.sub = '00000000-0000-4000-8000-00000000f2a2';
select public.redeem_household_invitation(current_setting('loom.test.invite'));
set request.jwt.claim.sub = '00000000-0000-4000-8000-00000000f2a1';
select set_config('loom.test.invite', public.create_household_invite(current_setting('loom.test.home')::uuid), true);
set request.jwt.claim.sub = '00000000-0000-4000-8000-00000000f2a3';
select public.redeem_household_invitation(current_setting('loom.test.invite'));

create function pg_temp.fails_with(p_sql text, p_error text) returns boolean language plpgsql as $$
begin
    execute p_sql;
    return false;
exception when others then
    if sqlerrm <> p_error then raise exception 'Expected %, got %', p_error, sqlerrm; end if;
    return true;
end;
$$;
create function pg_temp.sign_in(p_user uuid) returns void language sql as $$
    select set_config('request.jwt.claim.sub', p_user::text, true);
$$;

do $$
declare
    home uuid := current_setting('loom.test.home')::uuid;
    ana uuid := '00000000-0000-4000-8000-00000000f2a1';
    ben uuid := '00000000-0000-4000-8000-00000000f2a2';
    cat uuid := '00000000-0000-4000-8000-00000000f2a3';
    outsider uuid := '00000000-0000-4000-8000-00000000f2a4';
    trip uuid := gen_random_uuid();
    first_entry uuid := gen_random_uuid();
    month date := (date_trunc('month', now() at time zone 'Europe/Lisbon') + interval '1 month')::date;
begin
    perform pg_temp.sign_in(ana);
    perform public.save_savings_goal(home, trip, 0, 'Japan trip', 'trip', 400000, date '2099-10-01', true);
    perform public.add_savings_entry(home, trip, first_entry, ana, 9000, '', current_date, true);
    perform public.add_savings_entry(home, trip, first_entry, ana, 7000, '', current_date, true);
    assert (select amount_minor from public.savings_schedules where member_id = ana) = 7000, 'Saving again sends the corrected amount';
    perform public.add_savings_entry(home, trip, first_entry, ana, 7000, '', current_date, false);
    assert not exists (select 1 from public.savings_schedules), 'Saving again without monthly turns it off';
    perform loom_private.set_savings_schedule(home, trip, 7000);
    perform public.add_savings_entry(home, trip, first_entry, ana, 7000, '', current_date, false);
    assert exists (select 1 from public.savings_schedules), 'One entry leaves a schedule it did not start alone';
    perform public.stop_savings_schedule(home, trip);
    assert (select sum(amount_minor) from public.savings_entries) = 7000, 'A repeated request adds once';
    perform pg_temp.sign_in(ben);
    perform public.add_savings_entry(home, trip, gen_random_uuid(), ben, 3000, 'Birthday money', current_date, false);
    assert pg_temp.fails_with(format('select public.add_savings_entry(%L, %L, gen_random_uuid(), %L, -10001, '''', current_date, false)', home, trip, ben), 'savings.not_enough'),
        'Nobody takes out more than the goal holds';
    perform public.add_savings_entry(home, trip, gen_random_uuid(), ben, -5000, '', current_date, false);
    assert pg_temp.fails_with(format('select public.delete_savings_entry(%L, %L)', home, first_entry), 'savings.not_enough'),
        'Deleting money that was already taken out is refused';
    assert pg_temp.fails_with(format('select public.add_savings_entry(%L, %L, gen_random_uuid(), %L, 100, '''', current_date, false)', home, trip, outsider), 'savings.not_a_member');
    assert pg_temp.fails_with(format('select public.save_savings_goal(%L, %L, 9, ''x'', ''trip'', null, null, false)', home, trip), 'savings.changed');
    perform loom_private.set_savings_schedule(home, trip, 2500);
    perform loom_private.set_savings_schedule(home, trip, 4000);
    assert (select amount_minor from public.savings_schedules where member_id = ben) = 4000 and (select next_on from public.savings_schedules) = month,
        'Changing a monthly amount keeps one schedule, from the next 1st';
    perform pg_temp.sign_in(outsider);
    assert not exists (select 1 from public.savings_goals) and not exists (select 1 from public.savings_entries)
        and not exists (select 1 from public.savings_schedules), 'Outsiders see nothing';
    assert pg_temp.fails_with(format('select loom_private.set_savings_schedule(%L, %L, 1)', home, trip), 'savings.access_denied');
    assert pg_temp.fails_with('select loom_private.queue_home_work()', 'permission denied for function queue_home_work');
end $$;

reset role;
update public.savings_schedules set next_on = (date_trunc('month', now() at time zone 'Europe/Lisbon') - interval '1 month')::date;
select loom_private.queue_due_work();
select loom_private.queue_due_work();
do $$ begin
    assert (select count(*) from public.savings_entries where amount_minor = 4000) = 2, 'Each missed 1st is added exactly once';
    assert (select next_on from public.savings_schedules) > (now() at time zone 'Europe/Lisbon')::date;
end $$;
-- A reached goal stops saving by itself.
update public.savings_goals set target_minor = 5000;
update public.savings_schedules set next_on = date_trunc('month', now() at time zone 'Europe/Lisbon')::date;
select loom_private.queue_due_work();
do $$ begin
    assert not exists (select 1 from public.savings_schedules);
    assert (select count(*) from public.savings_entries where amount_minor = 4000) = 2;
end $$;
create function pg_temp.leaves(p_home uuid, p_user uuid) returns void language sql as $$
    update public.household_members set active = false where household_id = p_home and user_id = p_user;
$$;
create function pg_temp.returns(p_home uuid, p_user uuid) returns void language sql as $$
    update public.household_members set active = true where household_id = p_home and user_id = p_user;
$$;
do $$
declare
    home uuid := current_setting('loom.test.home')::uuid;
    ben uuid := '00000000-0000-4000-8000-00000000f2a2';
    goal uuid := (select id from public.savings_goals where household_id = current_setting('loom.test.home')::uuid limit 1);
begin
    perform pg_temp.sign_in(ben);
    perform loom_private.set_savings_schedule(home, goal, 100);
    perform pg_temp.leaves(home, ben);
    perform pg_temp.returns(home, ben);
    assert not exists (select 1 from public.savings_schedules), 'Coming back does not book the months in between';
end $$;
rollback;
