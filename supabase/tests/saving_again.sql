-- The app was closed before an answer came, so a form saves a record again under the same id.
begin;
insert into auth.users(id, email) values
    ('00000000-0000-4000-8000-00000000f5a1', 'again-owner@example.test'),
    ('00000000-0000-4000-8000-00000000f5a2', 'again-member@example.test');
set role authenticated;
set request.jwt.claim.sub = '00000000-0000-4000-8000-00000000f5a1';
select set_config('loom.test.home', public.create_household('Again home', 'EUR', 'Europe/Lisbon')::text, true);
select set_config('loom.test.invite', public.create_household_invite(current_setting('loom.test.home')::uuid), true);
set request.jwt.claim.sub = '00000000-0000-4000-8000-00000000f5a2';
select public.redeem_household_invitation(current_setting('loom.test.invite'));
create function pg_temp.sign_in(p_user uuid) returns void language sql as $$
    select set_config('request.jwt.claim.sub', p_user::text, true);
$$;

do $$
declare
    home uuid := current_setting('loom.test.home')::uuid;
    ana uuid := '00000000-0000-4000-8000-00000000f5a1';
    ben uuid := '00000000-0000-4000-8000-00000000f5a2';
    note uuid := gen_random_uuid();
    meal uuid := gen_random_uuid();
    goal uuid := gen_random_uuid();
    entry uuid := gen_random_uuid();
begin
    -- Each arrived, a housemate changed it, and it is saved again over the version now there.
    perform pg_temp.sign_in(ana);
    perform public.save_house_note(home, note, 0, 'wifi', 'Boiler', '', 'one');
    perform public.save_dinner_meal(home, meal, 0, null, 'Stew', 30, 3, '[{"name": "Fish", "amount": "1"}, {"name": "Rice", "amount": "2"}]', '', '{}');
    perform public.save_savings_goal(home, goal, 0, 'Kayak', 'trip', 40000, null, false);
    perform pg_temp.sign_in(ben);
    perform public.save_house_note(home, note, 1, 'wifi', 'Heating', '', 'two');
    perform public.save_dinner_meal(home, meal, 1, null, 'Soup', 30, 3, '[]', '', '{}');
    perform public.save_savings_goal(home, goal, 1, 'Boat', 'trip', 50000, null, false);
    perform public.add_savings_entry(home, goal, gen_random_uuid(), ben, 3000, '', current_date, false);

    perform pg_temp.sign_in(ana);
    perform public.save_house_note(home, note, 2, 'wifi', 'Boiler', '', 'three');
    assert (select value from public.house_notes where household_id = home) = 'three', 'One note, corrected';
    perform public.save_dinner_meal(home, meal, 2, null, 'Fish stew', 30, 3, '[{"name": "Cod", "amount": "1"}]', '', '{}');
    assert (select count(*) from public.dinner_meals where household_id = home) = 1, 'One meal';
    assert (select ingredients::text from public.dinner_meals where id = meal) like '%Cod%'
        and (select ingredients::text from public.dinner_meals where id = meal) not like '%Rice%', 'Its ingredients are replaced';
    perform public.save_savings_goal(home, goal, 2, 'Kayak', 'trip', 45000, null, false);
    assert (select target_minor from public.savings_goals where household_id = home) = 45000, 'One goal, corrected';
    assert (select sum(amount_minor) from public.savings_entries where goal_id = goal) = 3000, 'What was put in stays';

    -- An entry has no version. Saying it is monthly again keeps the one schedule it started.
    perform public.add_savings_entry(home, goal, entry, ana, 5000, '', current_date, true);
    perform public.add_savings_entry(home, goal, entry, ana, 6000, '', current_date, true);
    assert (select sum(amount_minor) from public.savings_entries where goal_id = goal) = 9000, 'It replaces the first try';
    assert (select amount_minor from public.savings_schedules where goal_id = goal) = 6000, 'One schedule, corrected';

    -- One that a housemate deleted meanwhile is added again.
    perform pg_temp.sign_in(ben);
    perform public.delete_house_note(home, note, 3);
    perform pg_temp.sign_in(ana);
    perform public.save_house_note(home, note, 0, 'wifi', 'Boiler', '', 'four');
    assert (select value from public.house_notes where household_id = home) = 'four', 'Added again once';
end $$;

-- The app knows a chore that arrived before by the name of its key.
do $$
declare
    home uuid := current_setting('loom.test.home')::uuid;
    chore uuid := gen_random_uuid();
    refused text;
begin
    insert into public.tasks(id, household_id, created_by, title, notification_enabled)
            values (chore, home, auth.uid(), 'Bins', false);
    begin
        insert into public.tasks(id, household_id, created_by, title, notification_enabled)
            values (chore, home, auth.uid(), 'Bins again', false);
    exception when unique_violation then
        get stacked diagnostics refused = constraint_name;
    end;
    if refused is distinct from 'reminders_pkey' then
        raise exception 'A repeated chore was refused by %', refused;
    end if;
end;
$$;

rollback;
