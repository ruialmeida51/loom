begin;
insert into auth.users(id, email) values
    ('00000000-0000-4000-8000-000000000e01', 'repeat-owner@example.test'),
    ('00000000-0000-4000-8000-000000000e02', 'repeat-alex@example.test'),
    ('00000000-0000-4000-8000-000000000e03', 'repeat-stranger@example.test');
set role authenticated;
set request.jwt.claim.sub = '00000000-0000-4000-8000-000000000e01';
select set_config('loom.rp.home', public.create_household('Repeat home', 'EUR', 'UTC')::text, true);
select set_config('loom.rp.invite', public.create_household_invite(current_setting('loom.rp.home')::uuid), true);
set request.jwt.claim.sub = '00000000-0000-4000-8000-000000000e02';
select public.redeem_household_invitation(current_setting('loom.rp.invite'));

-- Alex adds rent once and lets it repeat afterwards.
do $$
declare
    home uuid := current_setting('loom.rp.home')::uuid;
    you uuid := '00000000-0000-4000-8000-000000000e01';
    alex uuid := '00000000-0000-4000-8000-000000000e02';
    rent uuid := '00000000-0000-4000-8000-000000000e20';
    old_rent uuid := '00000000-0000-4000-8000-000000000e21';
    dinner uuid := '00000000-0000-4000-8000-000000000e22';
    shares jsonb := jsonb_build_object(you::text, 500, alex::text, 500);
    row record;
    bill public.recurring_expenses;
    first_bill uuid;
begin
    perform public.save_account_expense(p_id => rent, p_household_id => home, p_account_id => home,
        p_title => 'Rent', p_amount_minor => 1000, p_paid_by => alex, p_category => 'Bills',
        p_occurred_on => current_date, p_recurring => false, p_shares => shares, p_version => 0,
        p_split_method => 'equal', p_split_values => '{}'::jsonb);
    select * into row from public.account_expenses_with_shares where id = rent;
    assert row.bill_id is null and not row.repeats and not row.recurring, 'An expense starts without a bill';

    perform public.save_expense_and_set_repeat(p_id => rent, p_household_id => home, p_account_id => home,
        p_title => 'Rent', p_amount_minor => 1000, p_paid_by => alex, p_category => 'Bills',
        p_occurred_on => current_date, p_repeats => true, p_shares => shares, p_version => row.version,
        p_split_method => 'equal', p_split_values => '{}'::jsonb);
    select * into row from public.account_expenses_with_shares where id = rent;
    assert row.repeats and row.recurring and row.bill_id is not null and row.version = 2, 'It repeats from now on';
    assert row.manages_bill, 'Alex made the bill, so Alex may stop it';
    first_bill := row.bill_id;
    select * into bill from public.recurring_expenses where id = first_bill;
    assert bill.next_on > current_date and bill.next_on <= current_date + 31
        and bill.anchor_day = extract(day from current_date) and bill.amount_minor = 1000
        and bill.paid_by = alex and bill.shares = shares, 'The bill is the expense, a month later';

    -- The answer was lost and the same edit is sent again.
    perform public.save_expense_and_set_repeat(p_id => rent, p_household_id => home, p_account_id => home,
        p_title => 'Rent', p_amount_minor => 1000, p_paid_by => alex, p_category => 'Bills',
        p_occurred_on => current_date, p_repeats => true, p_shares => shares, p_version => 1,
        p_split_method => 'equal', p_split_values => '{}'::jsonb);
    assert (select count(*) from public.recurring_expenses where household_id = home) = 1, 'Sent again, there is still one bill';

    -- Stopping pauses it, and starting again is the same bill.
    perform public.save_expense_and_set_repeat(p_id => rent, p_household_id => home, p_account_id => home,
        p_title => 'Rent', p_amount_minor => 1000, p_paid_by => alex, p_category => 'Bills',
        p_occurred_on => current_date, p_repeats => false, p_shares => shares, p_version => 2,
        p_split_method => 'equal', p_split_values => '{}'::jsonb);
    select * into row from public.account_expenses_with_shares where id = rent;
    assert not row.repeats and row.recurring and row.bill_id = first_bill, 'Its bill is paused, not lost';
    perform public.save_expense_and_set_repeat(p_id => rent, p_household_id => home, p_account_id => home,
        p_title => 'Rent', p_amount_minor => 1000, p_paid_by => alex, p_category => 'Bills',
        p_occurred_on => current_date, p_repeats => true, p_shares => shares, p_version => 3,
        p_split_method => 'equal', p_split_values => '{}'::jsonb);
    select * into row from public.account_expenses_with_shares where id = rent;
    assert row.repeats and row.bill_id = first_bill, 'The same bill carries on';

    -- An older app saves the expense as it always did, and the bill stays as it is.
    perform public.save_account_expense(p_id => rent, p_household_id => home, p_account_id => home,
        p_title => 'Rent', p_amount_minor => 1000, p_paid_by => alex, p_category => 'Bills',
        p_occurred_on => current_date, p_recurring => true, p_shares => shares, p_version => 4,
        p_split_method => 'equal', p_split_values => '{}'::jsonb);
    assert (select active from public.recurring_expenses where id = first_bill), 'An ordinary edit leaves the bill alone';

    -- A stale edit changes neither.
    begin
        perform public.save_expense_and_set_repeat(p_id => rent, p_household_id => home, p_account_id => home,
            p_title => 'Rent, stale', p_amount_minor => 1000, p_paid_by => alex, p_category => 'Bills',
            p_occurred_on => current_date, p_repeats => false, p_shares => shares, p_version => 2,
            p_split_method => 'equal', p_split_values => '{}'::jsonb);
        raise exception 'A stale edit was saved';
    exception when raise_exception then if sqlerrm <> 'expenses.record_changed' then raise; end if; end;
    assert (select active from public.recurring_expenses where id = first_bill), 'A stale edit does not stop the bill';

    -- Its bill was deleted, so it can start a new one.
    perform public.delete_recurring_expense(home, first_bill,
        (select version from public.recurring_expenses where id = first_bill));
    select * into row from public.account_expenses_with_shares where id = rent;
    assert row.bill_id is null and not row.repeats and row.recurring, 'A deleted bill is not offered';
    perform public.save_expense_and_set_repeat(p_id => rent, p_household_id => home, p_account_id => home,
        p_title => 'Rent', p_amount_minor => 1000, p_paid_by => alex, p_category => 'Bills',
        p_occurred_on => current_date, p_repeats => true, p_shares => shares, p_version => row.version,
        p_split_method => 'equal', p_split_values => '{}'::jsonb);
    select * into row from public.account_expenses_with_shares where id = rent;
    assert row.repeats and row.bill_id <> first_bill, 'It gets a bill of its own again';

    -- The months since an old expense are not filled in.
    perform public.save_account_expense(p_id => old_rent, p_household_id => home, p_account_id => home,
        p_title => 'Old rent', p_amount_minor => 1000, p_paid_by => alex, p_category => 'Bills',
        p_occurred_on => date '2025-01-31', p_recurring => false, p_shares => shares, p_version => 0,
        p_split_method => 'equal', p_split_values => '{}'::jsonb);
    perform public.save_expense_and_set_repeat(p_id => old_rent, p_household_id => home, p_account_id => home,
        p_title => 'Old rent', p_amount_minor => 1000, p_paid_by => alex, p_category => 'Bills',
        p_occurred_on => date '2025-01-31', p_repeats => true, p_shares => shares, p_version => 1,
        p_split_method => 'equal', p_split_values => '{}'::jsonb);
    select b.* into bill from public.recurring_expenses b
        join public.account_expenses_with_shares e on e.bill_id = b.id where e.id = old_rent;
    assert bill.anchor_day = 31 and bill.next_on > current_date and bill.next_on <= current_date + 62,
        'An old expense repeats from the next time its day comes';

    -- A bill stays in the account's currency.
    perform public.save_account_expense(p_id => dinner, p_household_id => home, p_account_id => home,
        p_title => 'Dinner', p_amount_minor => 1000, p_paid_by => alex, p_category => 'Food',
        p_occurred_on => current_date, p_recurring => false, p_shares => shares, p_version => 0,
        p_split_method => 'equal', p_split_values => '{}'::jsonb);
    begin
        perform public.save_expense_and_set_repeat(p_id => dinner, p_household_id => home, p_account_id => home,
            p_title => 'Dinner', p_amount_minor => 1154, p_paid_by => alex, p_category => 'Food',
            p_occurred_on => current_date, p_repeats => true,
            p_shares => jsonb_build_object(alex::text, 1154), p_version => 1,
            p_split_method => 'equal', p_split_values => '{}'::jsonb,
            p_original_currency => 'USD', p_original_amount_minor => 1000, p_exchange_rate => 1.154);
        raise exception 'A bill took another currency';
    exception when raise_exception then if sqlerrm <> 'expenses.recurring_single_currency' then raise; end if; end;
    assert (select version from public.account_expenses_with_shares where id = dinner) = 1, 'Nothing of it was saved';
end;
$$;

-- A stranger reads and changes none of it.
set request.jwt.claim.sub = '00000000-0000-4000-8000-000000000e03';
do $$
begin
    assert not exists(select 1 from public.account_expenses_with_shares), 'A stranger sees no expenses';
    begin
        perform public.save_expense_and_set_repeat(p_id => '00000000-0000-4000-8000-000000000e20',
            p_household_id => current_setting('loom.rp.home')::uuid,
            p_account_id => current_setting('loom.rp.home')::uuid,
            p_title => 'Mine', p_amount_minor => 1000, p_paid_by => '00000000-0000-4000-8000-000000000e03',
            p_category => 'Bills', p_occurred_on => current_date, p_repeats => false,
            p_shares => '{"00000000-0000-4000-8000-000000000e03": 1000}'::jsonb, p_version => 6,
            p_split_method => 'equal', p_split_values => '{}'::jsonb);
        raise exception 'A stranger changed an expense';
    exception when raise_exception then if sqlerrm <> 'expenses.account_access_denied' then raise; end if; end;
end;
$$;

-- Somebody who pays for one expense cannot stop a bill that is neither theirs nor their home's.
set request.jwt.claim.sub = '00000000-0000-4000-8000-000000000e01';
do $$
declare
    home uuid := current_setting('loom.rp.home')::uuid;
    you uuid := '00000000-0000-4000-8000-000000000e01';
    alex uuid := '00000000-0000-4000-8000-000000000e02';
    power uuid := '00000000-0000-4000-8000-000000000e30';
begin
    perform public.save_account_expense(p_id => power, p_household_id => home, p_account_id => home,
        p_title => 'Power', p_amount_minor => 1000, p_paid_by => you, p_category => 'Bills',
        p_occurred_on => current_date, p_recurring => true,
        p_shares => jsonb_build_object(you::text, 500, alex::text, 500), p_version => 0,
        p_split_method => 'equal', p_split_values => '{}'::jsonb);
    -- This month Alex paid.
    perform public.save_account_expense(p_id => power, p_household_id => home, p_account_id => home,
        p_title => 'Power', p_amount_minor => 1000, p_paid_by => alex, p_category => 'Bills',
        p_occurred_on => current_date, p_recurring => true,
        p_shares => jsonb_build_object(you::text, 500, alex::text, 500), p_version => 1,
        p_split_method => 'equal', p_split_values => '{}'::jsonb);
end;
$$;
set request.jwt.claim.sub = '00000000-0000-4000-8000-000000000e02';
do $$
declare
    home uuid := current_setting('loom.rp.home')::uuid;
    you uuid := '00000000-0000-4000-8000-000000000e01';
    alex uuid := '00000000-0000-4000-8000-000000000e02';
    power uuid := '00000000-0000-4000-8000-000000000e30';
begin
    begin
        perform public.save_expense_and_set_repeat(p_id => power, p_household_id => home, p_account_id => home,
            p_title => 'Power', p_amount_minor => 1000, p_paid_by => alex, p_category => 'Bills',
            p_occurred_on => current_date, p_repeats => false,
            p_shares => jsonb_build_object(you::text, 500, alex::text, 500), p_version => 2,
            p_split_method => 'equal', p_split_values => '{}'::jsonb);
        raise exception 'Somebody else''s bill was stopped';
    exception when raise_exception then
        if sqlerrm <> 'expenses.message_only_the_payer_creator_or_household_owner_can_manage' then raise; end if;
    end;
    assert (select repeats and not manages_bill
        from public.account_expenses_with_shares where id = power), 'It still repeats, and Alex is told so';
    assert not exists(select 1 from jsonb_array_elements(public.household_activity(home)) line
        where line->>'subject' = 'Power'), 'What starts as a bill is not in the activity';
end;
$$;

-- Somebody who may not edit an expense cannot make a bill of it by sending its last edit again.
set request.jwt.claim.sub = '00000000-0000-4000-8000-000000000e01';
do $$
declare
    home uuid := current_setting('loom.rp.home')::uuid;
    you uuid := '00000000-0000-4000-8000-000000000e01';
    lamp uuid := '00000000-0000-4000-8000-000000000e40';
    v integer;
begin
    for v in 0..1 loop
        perform public.save_account_expense(p_id => lamp, p_household_id => home, p_account_id => home,
            p_title => 'Lamp ' || v, p_amount_minor => 1000, p_paid_by => you, p_category => 'Other',
            p_occurred_on => current_date, p_recurring => false,
            p_shares => jsonb_build_object(you::text, 1000), p_version => v,
            p_split_method => 'equal', p_split_values => '{}'::jsonb);
    end loop;
end;
$$;
set request.jwt.claim.sub = '00000000-0000-4000-8000-000000000e02';
do $$
declare
    home uuid := current_setting('loom.rp.home')::uuid;
    you uuid := '00000000-0000-4000-8000-000000000e01';
    lamp uuid := '00000000-0000-4000-8000-000000000e40';
begin
    begin
        perform public.save_expense_and_set_repeat(p_id => lamp, p_household_id => home, p_account_id => home,
            p_title => 'Lamp 1', p_amount_minor => 1000, p_paid_by => you, p_category => 'Other',
            p_occurred_on => current_date, p_repeats => true,
            p_shares => jsonb_build_object(you::text, 1000), p_version => 1,
            p_split_method => 'equal', p_split_values => '{}'::jsonb);
        raise exception 'Somebody else''s expense became a bill';
    exception when raise_exception then if sqlerrm <> 'expenses.account_access_denied' then raise; end if; end;
    assert (select bill_id is null from public.account_expenses_with_shares where id = lamp), 'It has no bill';
end;
$$;

-- Alex hands the expense to somebody else and lets it repeat, and the answer is lost: sent again, it
-- is still answered.
do $$
declare
    home uuid := current_setting('loom.rp.home')::uuid;
    you uuid := '00000000-0000-4000-8000-000000000e01';
    alex uuid := '00000000-0000-4000-8000-000000000e02';
    hoover uuid := '00000000-0000-4000-8000-000000000e41';
    v integer;
begin
    set local request.jwt.claim.sub = '00000000-0000-4000-8000-000000000e01';
    perform public.save_account_expense(p_id => hoover, p_household_id => home, p_account_id => home,
        p_title => 'Hoover', p_amount_minor => 1000, p_paid_by => alex, p_category => 'Other',
        p_occurred_on => current_date, p_recurring => false,
        p_shares => jsonb_build_object(you::text, 1000), p_version => 0,
        p_split_method => 'equal', p_split_values => '{}'::jsonb);
    set local request.jwt.claim.sub = '00000000-0000-4000-8000-000000000e02';
    for v in 1..2 loop
        perform public.save_expense_and_set_repeat(p_id => hoover, p_household_id => home, p_account_id => home,
            p_title => 'Hoover', p_amount_minor => 1000, p_paid_by => you, p_category => 'Other',
            p_occurred_on => current_date, p_repeats => true,
            p_shares => jsonb_build_object(you::text, 1000), p_version => 1,
            p_split_method => 'equal', p_split_values => '{}'::jsonb);
    end loop;
    assert (select count(*) from public.recurring_expenses where title = 'Hoover') = 1, 'There is one bill';
end;
$$;

-- An expense stays in the activity when it became a bill later on.
reset role;
update public.recurring_expenses set created_at = created_at + interval '1 minute'
    where title = 'Old rent' and household_id = current_setting('loom.rp.home')::uuid;
set role authenticated;
do $$
begin
    assert exists(select 1
        from jsonb_array_elements(public.household_activity(current_setting('loom.rp.home')::uuid)) line
        where line->>'subject' = 'Old rent'), 'It was added by somebody, and still is';
end;
$$;

reset role;
do $$
begin
    assert loom_private.next_day_after(date '2025-01-30', 31) = date '2025-01-31', 'Still to come this month';
    assert loom_private.next_day_after(date '2025-01-31', 31) = date '2025-02-28', 'The last day of a short month';
    assert loom_private.next_day_after(date '2025-02-28', 31) = date '2025-03-31', 'And the right day after it';
    assert loom_private.next_day_after(date '2025-12-20', 5) = date '2026-01-05', 'Over the new year';
end;
$$;
rollback;
