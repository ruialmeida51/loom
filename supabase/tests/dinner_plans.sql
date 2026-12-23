begin;
insert into auth.users(id, email) values
    ('00000000-0000-4000-8000-00000000f3a1', 'dinner-owner@example.test'),
    ('00000000-0000-4000-8000-00000000f3a2', 'dinner-member@example.test'),
    ('00000000-0000-4000-8000-00000000f3a3', 'dinner-third@example.test'),
    ('00000000-0000-4000-8000-00000000f3a4', 'dinner-outsider@example.test');
set role authenticated;
set request.jwt.claim.sub = '00000000-0000-4000-8000-00000000f3a1';
select set_config('loom.test.home', public.create_household('Dinner home', 'EUR', 'Europe/Lisbon')::text, true);
select set_config('loom.test.invite', public.create_household_invite(current_setting('loom.test.home')::uuid), true);
set request.jwt.claim.sub = '00000000-0000-4000-8000-00000000f3a2';
select public.redeem_household_invitation(current_setting('loom.test.invite'));
set request.jwt.claim.sub = '00000000-0000-4000-8000-00000000f3a1';
select set_config('loom.test.invite', public.create_household_invite(current_setting('loom.test.home')::uuid), true);
set request.jwt.claim.sub = '00000000-0000-4000-8000-00000000f3a3';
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
    ana uuid := '00000000-0000-4000-8000-00000000f3a1';
    ben uuid := '00000000-0000-4000-8000-00000000f3a2';
    cat uuid := '00000000-0000-4000-8000-00000000f3a3';
    outsider uuid := '00000000-0000-4000-8000-00000000f3a4';
    curry uuid := gen_random_uuid();
    lines jsonb := '[{"name": "Chickpeas", "amount": "2 tins"}]';
begin
    perform pg_temp.sign_in(ana);
    perform public.save_dinner_meal(home, curry, 0, null, 'Chickpea cury', 30, 3, lines, '', array[ben]);
    perform public.save_dinner_meal(home, curry, 0, null, 'Chickpea curry', 30, 3, lines, '', array[ben]);
    assert pg_temp.fails_with(format('select public.save_dinner_meal(%L, gen_random_uuid(), 0, null, ''x'', 1, 1, ''[{"name": " "}]'', '''', ''{}'')', home), 'dinner.invalid_ingredient');
    assert pg_temp.fails_with(format('select public.save_dinner_meal(%L, gen_random_uuid(), 0, null, ''x'', 1, 1, ''[]'', '''', array[%L::uuid])', home, outsider), 'dinner.not_a_member');
    perform public.save_dinner_meal(home, gen_random_uuid(), 0, 'bras', 'Our bacalhau', 40, 4, '[]', '', '{}');
    assert pg_temp.fails_with(format('select public.save_dinner_meal(%L, gen_random_uuid(), 0, ''bras'', ''Again'', 40, 4, ''[]'', '''', ''{}'')', home), 'dinner.changed'),
        'A starter meal has one version per home';
    perform public.plan_dinners(home, jsonb_build_array(
        jsonb_build_object('day', '2026-12-21', 'kind', 'meal', 'meal_id', curry, 'title', 'Chickpea curry', 'cook_id', ben),
        jsonb_build_object('day', '2026-12-22', 'kind', 'leftovers')));
    perform pg_temp.sign_in(ben);
    assert (select count(*) from public.dinner_days) = 2;
    perform public.plan_dinners(home, '[{"day": "2026-12-22", "kind": "away", "title": "Porto weekend"}]');
    perform public.plan_dinners(home, '[{"day": "2026-12-22"}]');
    assert (select count(*) from public.dinner_days) = 1, 'A day with no kind is cleared';
    perform public.plan_dinners(home, '[{"day": "2026-12-21", "kind": "away", "only_if_empty": true}, {"day": "2026-12-24", "kind": "away", "only_if_empty": true}]');
    assert (select count(*) from public.dinner_days where kind = 'away') = 1, 'Filling the week keeps what somebody planned';
    perform public.plan_dinners(home, '[{"day": "2026-12-24"}]');
    perform public.delete_dinner_meal(home, curry, 1);
    assert (select title from public.dinner_days) = 'Chickpea curry' and (select meal_id from public.dinner_days) is null,
        'Deleting a meal keeps what was cooked';
    assert pg_temp.fails_with(format('select public.plan_dinners(%L, ''[{"day": "2026-12-23", "kind": "meal", "meal_id": "%s"}]'')', home, curry), 'dinner.not_found');
    perform pg_temp.sign_in(outsider);
    assert not exists (select 1 from public.dinner_days) and not exists (select 1 from public.dinner_meals), 'Outsiders see nothing';
    assert pg_temp.fails_with(format('select public.plan_dinners(%L, ''[{"day": "2026-12-23"}]'')', home), 'dinner.access_denied');
end $$;
reset role;
do $$
declare
    home uuid := current_setting('loom.test.home')::uuid;
    cat uuid := '00000000-0000-4000-8000-00000000f3a3';
begin
    insert into public.dinner_days(household_id, day, kind, cook_id) values (home, current_date + 2, 'leftovers', cat);
    update public.household_members set active = false where household_id = home and user_id = cat;
    assert (select cook_id from public.dinner_days where day = current_date + 2) is null, 'Somebody who left is not cooking';
end $$;
rollback;
