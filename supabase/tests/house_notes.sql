begin;
insert into auth.users(id, email) values
    ('00000000-0000-4000-8000-00000000f1a1', 'house-owner@example.test'),
    ('00000000-0000-4000-8000-00000000f1a2', 'house-member@example.test'),
    ('00000000-0000-4000-8000-00000000f1a3', 'house-third@example.test'),
    ('00000000-0000-4000-8000-00000000f1a4', 'house-outsider@example.test');
set role authenticated;
set request.jwt.claim.sub = '00000000-0000-4000-8000-00000000f1a1';
select set_config('loom.test.home', public.create_household('Notes home', 'EUR', 'Europe/Lisbon')::text, true);
select set_config('loom.test.invite', public.create_household_invite(current_setting('loom.test.home')::uuid), true);
set request.jwt.claim.sub = '00000000-0000-4000-8000-00000000f1a2';
select public.redeem_household_invitation(current_setting('loom.test.invite'));
set request.jwt.claim.sub = '00000000-0000-4000-8000-00000000f1a1';
select set_config('loom.test.invite', public.create_household_invite(current_setting('loom.test.home')::uuid), true);
set request.jwt.claim.sub = '00000000-0000-4000-8000-00000000f1a3';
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
    ana uuid := '00000000-0000-4000-8000-00000000f1a1';
    ben uuid := '00000000-0000-4000-8000-00000000f1a2';
    cat uuid := '00000000-0000-4000-8000-00000000f1a3';
    outsider uuid := '00000000-0000-4000-8000-00000000f1a4';
    note uuid := gen_random_uuid();
begin
    perform pg_temp.sign_in(ana);
    perform public.save_house_note(home, note, 0, 'wifi', ' NestHome ', '', 'plants-need-water');
    assert (select title from public.house_notes where id = note) = 'NestHome', 'Titles are trimmed';
    perform pg_temp.sign_in(ben);
    assert (select value from public.house_notes where id = note) = 'plants-need-water', 'Everyone at home reads it';
    perform public.save_house_note(home, note, 1, 'wifi', 'NestHome 5G', '', 'new-password');
    assert pg_temp.fails_with(format('select public.save_house_note(%L, %L, 1, ''wifi'', ''Old'', '''', '''')', home, note), 'notes.changed'),
        'An edit made from an old copy is refused';
    assert pg_temp.fails_with(format('select public.delete_house_note(%L, %L, 1)', home, note), 'notes.changed');
    perform pg_temp.sign_in(outsider);
    assert not exists (select 1 from public.house_notes), 'Outsiders see nothing';
    assert pg_temp.fails_with(format('select public.save_house_note(%L, %L, 2, ''wifi'', ''Mine'', '''', '''')', home, note), 'notes.access_denied');
    assert pg_temp.fails_with(format('insert into public.house_notes(id, household_id, kind, title, created_by) values (gen_random_uuid(), %L, ''other'', ''x'', %L)', home, ana),
        'permission denied for table house_notes'), 'Notes are only written through the checked functions';
    perform pg_temp.sign_in(ana);
    perform public.delete_house_note(home, note, 2);
    assert not exists (select 1 from public.house_notes);
end $$;
rollback;
