begin;
insert into auth.users(id, email) values
    ('00000000-0000-4000-8000-000000000e01', 'month-owner@example.test'),
    ('00000000-0000-4000-8000-000000000e02', 'month-member@example.test'),
    ('00000000-0000-4000-8000-000000000e03', 'month-outsider@example.test');
set role authenticated;
set request.jwt.claim.sub = '00000000-0000-4000-8000-000000000e01';
select set_config('loom.month.home', public.create_household('Month home', 'EUR', 'UTC')::text, true);
select set_config('loom.month.invite', public.create_household_invite(current_setting('loom.month.home')::uuid), true);
set request.jwt.claim.sub = '00000000-0000-4000-8000-000000000e02';
select public.redeem_household_invitation(current_setting('loom.month.invite'));
set request.jwt.claim.sub = '00000000-0000-4000-8000-000000000e01';
select public.save_expense_account(current_setting('loom.month.home')::uuid,
    '00000000-0000-4000-8000-000000000e10', 'Porto trip', 'EUR',
    array['00000000-0000-4000-8000-000000000e01'::uuid, '00000000-0000-4000-8000-000000000e02'::uuid], false, 0);

do $$
declare
    home uuid := current_setting('loom.month.home')::uuid;
    trip uuid := '00000000-0000-4000-8000-000000000e10';
    owner_id uuid := '00000000-0000-4000-8000-000000000e01';
    member_id uuid := '00000000-0000-4000-8000-000000000e02';
begin
    perform public.save_account_expense('00000000-0000-4000-8000-000000000e30', home, trip, 'Hostel', 12000, owner_id,
        'Other', date '2026-03-31', false, jsonb_build_object(owner_id::text, 9000, member_id::text, 3000), 0, 'amounts',
        jsonb_build_object(owner_id::text, 9000, member_id::text, 3000));
    perform public.save_account_expense('00000000-0000-4000-8000-000000000e31', home, trip, 'Dinner', 4000, member_id,
        'Food', date '2026-04-01', false, jsonb_build_object(owner_id::text, 2000, member_id::text, 2000), 0, 'equal', '{}'::jsonb);
    perform public.save_account_expense('00000000-0000-4000-8000-000000000e32', home, trip, 'Train', 3000, member_id,
        'Other', date '2026-04-30', false, jsonb_build_object(owner_id::text, 3000), 0, 'equal', '{}'::jsonb);
    perform public.save_account_expense('00000000-0000-4000-8000-000000000e33', home, home, 'Groceries', 999, member_id,
        'Food', date '2026-04-02', false, jsonb_build_object(owner_id::text, 999), 0, 'equal', '{}'::jsonb);

    assert (select share_minor from public.account_month_spending
        where account_id = trip and month = date '2026-04-01' and user_id = owner_id) = 5000,
        'A month holds its first and last day, whoever paid';
    assert (select sum(share_minor) from public.account_month_spending
        where account_id = trip and month = date '2026-04-01') = 7000,
        'Everyone''s shares add up to what the account spent that month';
    assert (select sum(share_minor) from public.account_month_spending
        where account_id = trip and month = date '2026-03-01') = 12000;

    perform public.delete_account_expense(home, trip, '00000000-0000-4000-8000-000000000e31',
        (select version from public.expenses where id = '00000000-0000-4000-8000-000000000e31'));
    assert (select sum(share_minor) from public.account_month_spending
        where account_id = trip and month = date '2026-04-01') = 3000,
        'Deleted expenses no longer count';

    perform set_config('request.jwt.claim.sub', '00000000-0000-4000-8000-000000000e03', true);
    assert not exists(select 1 from public.account_month_spending where household_id = home),
        'Outsiders see nothing';
end $$;
rollback;
