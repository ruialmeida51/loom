begin;
insert into auth.users(id, email) values
    ('00000000-0000-4000-8000-00000000f5a1', 'house-owner@example.test'),
    ('00000000-0000-4000-8000-00000000f5a2', 'house-member@example.test'),
    ('00000000-0000-4000-8000-00000000f5a3', 'house-third@example.test'),
    ('00000000-0000-4000-8000-00000000f5a4', 'house-outsider@example.test');
set role authenticated;
set request.jwt.claim.sub = '00000000-0000-4000-8000-00000000f5a1';
select set_config('loom.test.home', public.create_household('Activity home', 'EUR', 'Europe/Lisbon')::text, true);
select set_config('loom.test.invite', public.create_household_invite(current_setting('loom.test.home')::uuid), true);
set request.jwt.claim.sub = '00000000-0000-4000-8000-00000000f5a2';
select public.redeem_household_invitation(current_setting('loom.test.invite'));
set request.jwt.claim.sub = '00000000-0000-4000-8000-00000000f5a1';
select set_config('loom.test.invite', public.create_household_invite(current_setting('loom.test.home')::uuid), true);
set request.jwt.claim.sub = '00000000-0000-4000-8000-00000000f5a3';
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
    ana uuid := '00000000-0000-4000-8000-00000000f5a1';
    ben uuid := '00000000-0000-4000-8000-00000000f5a2';
    cat uuid := '00000000-0000-4000-8000-00000000f5a3';
    outsider uuid := '00000000-0000-4000-8000-00000000f5a4';
    list uuid := gen_random_uuid();
    goal uuid := gen_random_uuid();
    recent jsonb;
begin
    perform pg_temp.sign_in(ana);
    perform public.save_account_expense(gen_random_uuid(), home, home, 'Friday dinner', 5400, ana, 'Food', current_date, false,
        jsonb_build_object(ana::text, 2700, ben::text, 2700), 0, 'equal', '{}'::jsonb);
    perform public.save_savings_goal(home, goal, 0, 'Japan trip', 'trip', null, null, false);
    perform public.add_savings_entry(home, goal, gen_random_uuid(), ben, 1000, '', current_date, false);
    perform pg_temp.sign_in(ben);
    recent := public.household_activity(home);
    assert recent @> jsonb_build_array(jsonb_build_object('kind', 'expense', 'actor_id', ana, 'subject', 'Friday dinner', 'amount_minor', 5400, 'currency', 'EUR'));
    assert recent @> jsonb_build_array(jsonb_build_object('kind', 'savings', 'actor_id', ben, 'subject', 'Japan trip', 'amount_minor', 1000));
    perform pg_temp.sign_in(outsider);
    assert pg_temp.fails_with(format('select public.household_activity(%L)', home), 'notes.access_denied');
end $$;
rollback;
