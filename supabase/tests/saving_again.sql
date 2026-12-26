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

-- An edit whose answer was lost is sent again with the version it was made on.
do $$
declare
    home uuid := current_setting('loom.test.home')::uuid;
    ana uuid := '00000000-0000-4000-8000-00000000f5a1';
    ben uuid := '00000000-0000-4000-8000-00000000f5a2';
    trip uuid := gen_random_uuid();
    dinner uuid := gen_random_uuid();
    goal uuid := gen_random_uuid();
begin
    perform pg_temp.sign_in(ana);
    perform public.save_expense_account(home, trip, 'Porto', 'EUR', array[ana, ben], false, 0);
    for n in 1..2 loop
        perform public.save_expense_account(home, trip, ' Porto trip ', 'EUR', array[ben, ana], false, 1);
    end loop;
    assert (select version from public.expense_accounts where id = trip) = 2, 'One rename';
    begin
        perform public.save_expense_account(home, trip, 'Another name', 'EUR', array[ana, ben], false, 1);
        raise exception 'A different name was taken for the same edit';
    exception when raise_exception then if sqlerrm <> 'expenses.record_changed' then raise; end if; end;
    perform public.save_expense_account(home, trip, 'Lisbon', 'EUR', array[ana, ben], false, 2);
    begin
        perform public.save_expense_account(home, trip, 'Porto trip', 'EUR', array[ana, ben], false, 1);
        raise exception 'A later edit was hidden';
    exception when raise_exception then if sqlerrm <> 'expenses.record_changed' then raise; end if; end;

    -- Paid in pounds, and handed over to somebody else by the person who had paid.
    perform public.save_account_expense(dinner, home, trip, 'Dinner', 5542, ben, 'Food', current_date, false,
        jsonb_build_object(ana, 2771, ben, 2771), 0, 'equal', '{}', 'GBP', 4800, 1.1546);
    perform pg_temp.sign_in(ben);
    for n in 1..2 loop
        perform public.save_account_expense(dinner, home, trip, 'Late dinner', 5542, ana, 'Food', current_date, false,
            jsonb_build_object(ana, 2771, ben, 2771), 1, 'equal', '{}', 'GBP', 4800, 1.1546);
    end loop;
    assert (select version = 2 and paid_by = ana from public.expenses where id = dinner), 'One edit';
    for n in 1..4 loop
        begin
            perform public.save_account_expense(dinner, home, trip, case n when 1 then 'Lunch' else 'Late dinner' end, 5542, ana,
                'Food', case n when 2 then current_date - 1 else current_date end, false,
                case n when 3 then jsonb_build_object(ana, 5542) else jsonb_build_object(ana, 2771, ben, 2771) end,
                1, 'equal', '{}', case when n <> 4 then 'GBP' end, case when n <> 4 then 4800 end, case when n <> 4 then 1.1546 end);
            raise exception 'A different expense was taken for the same edit';
        exception when raise_exception then
            if sqlerrm not in ('expenses.record_changed', 'expenses.account_access_denied') then raise; end if;
        end;
    end loop;

    perform pg_temp.sign_in(ana);
    perform public.save_savings_goal(home, goal, 0, 'Sofa', 'home', null, null, false);
    for n in 1..2 loop
        perform public.save_savings_goal(home, goal, 1, 'Big sofa', 'home', null, null, true);
    end loop;
    assert (select version from public.savings_goals where id = goal) = 2, 'One edit';
    begin
        perform public.save_savings_goal(home, goal, 1, 'Big sofa', 'home', 90000, null, true);
        raise exception 'A different target was taken for the same edit';
    exception when raise_exception then if sqlerrm <> 'savings.changed' then raise; end if; end;
    begin
        perform public.delete_savings_goal(home, goal, 1);
        raise exception 'A goal somebody changed was deleted';
    exception when raise_exception then if sqlerrm <> 'savings.changed' then raise; end if; end;
    perform public.delete_savings_goal(home, goal, 2);
    perform public.delete_savings_goal(home, goal, 2);
    assert not exists (select 1 from public.savings_goals where id = goal), 'Deleting it twice is harmless';

    -- The last goal there is room for can be asked for again; one more cannot be added.
    perform public.save_savings_goal(home, gen_random_uuid(), 0, 'Goal ' || n, 'gift', null, null, false)
    from generate_series(1, 49 - (select count(*)::integer from public.savings_goals where household_id = home)) as n;
    for n in 1..2 loop
        perform public.save_savings_goal(home, goal, 0, 'The fiftieth', 'gift', null, null, false);
    end loop;
    assert (select count(*) from public.savings_goals where household_id = home) = 50;
    begin
        perform public.save_savings_goal(home, gen_random_uuid(), 0, 'One more', 'gift', null, null, false);
        raise exception 'A 51st goal was added';
    exception when raise_exception then if sqlerrm <> 'savings.too_many' then raise; end if; end;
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
