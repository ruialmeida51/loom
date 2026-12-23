begin;
insert into auth.users(id, email) values
    ('00000000-0000-4000-8000-00000000f4a1', 'wishlists-owner@example.test'),
    ('00000000-0000-4000-8000-00000000f4a2', 'wishlists-member@example.test'),
    ('00000000-0000-4000-8000-00000000f4a3', 'wishlists-third@example.test'),
    ('00000000-0000-4000-8000-00000000f4a4', 'wishlists-outsider@example.test');
set role authenticated;
set request.jwt.claim.sub = '00000000-0000-4000-8000-00000000f4a1';
select set_config('loom.test.home', public.create_household('Wishes home', 'EUR', 'Europe/Lisbon')::text, true);
select set_config('loom.test.invite', public.create_household_invite(current_setting('loom.test.home')::uuid), true);
set request.jwt.claim.sub = '00000000-0000-4000-8000-00000000f4a2';
select public.redeem_household_invitation(current_setting('loom.test.invite'));
set request.jwt.claim.sub = '00000000-0000-4000-8000-00000000f4a1';
select set_config('loom.test.invite', public.create_household_invite(current_setting('loom.test.home')::uuid), true);
set request.jwt.claim.sub = '00000000-0000-4000-8000-00000000f4a3';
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
    ana uuid := '00000000-0000-4000-8000-00000000f4a1';
    ben uuid := '00000000-0000-4000-8000-00000000f4a2';
    cat uuid := '00000000-0000-4000-8000-00000000f4a3';
    outsider uuid := '00000000-0000-4000-8000-00000000f4a4';
    boots uuid := gen_random_uuid();
    book uuid := gen_random_uuid();
    untouched jsonb;
begin
    perform pg_temp.sign_in(ana);
    perform public.save_wish(home, boots, 0, 'Hiking boots', 'Size 41', '', 13000);
    perform public.save_wish(home, book, 0, 'Cookbook', '', 'https://example.org/book', null);
    untouched := public.household_wishlists(home);

    perform pg_temp.sign_in(ben);
    perform public.claim_wish(home, boots, 5000);
    perform public.claim_wish(home, book, null);
    perform pg_temp.sign_in(cat);
    assert pg_temp.fails_with(format('select public.claim_wish(%L, %L, null)', home, book), 'wishlists.taken'), 'One person per present';
    assert pg_temp.fails_with(format('select public.claim_wish(%L, %L, null)', home, boots), 'wishlists.taken');
    assert pg_temp.fails_with(format('select public.claim_wish(%L, %L, 8001)', home, boots), 'wishlists.too_much');
    perform public.claim_wish(home, boots, 4000);
    perform public.set_wish_buyer(home, boots, cat);
    perform pg_temp.sign_in(ben);
    perform public.set_wish_paid_back(home, boots, true);
    assert public.household_wishlists(home) -> 'wishes' @> jsonb_build_array(jsonb_build_object('id', boots, 'claims',
        jsonb_build_array(jsonb_build_object('user_id', ben, 'amount_minor', 5000, 'paid_back', true)))), 'Givers see each other';
    perform public.set_wish_buyer(home, boots, ben);
    perform public.set_wish_buyer(home, boots, cat);
    assert not public.household_wishlists(home)::text like '%"paid_back": true%', 'A new buyer starts from nothing';

    -- The secret itself.
    perform pg_temp.sign_in(ana);
    assert public.household_wishlists(home) = untouched, 'Its owner reads exactly what they read before anyone took anything';
    assert pg_temp.fails_with('select 1 from public.wish_claims', 'permission denied for table wish_claims');
    assert pg_temp.fails_with('select 1 from public.wishes', 'permission denied for table wishes');
    assert pg_temp.fails_with('select 1 from public.gift_ideas', 'permission denied for table gift_ideas');
    assert pg_temp.fails_with(format('select public.claim_wish(%L, %L, null)', home, boots), 'wishlists.not_found');
    assert pg_temp.fails_with(format('select public.claim_wish(%L, %L, null)', home, gen_random_uuid()), 'wishlists.not_found'),
        'A taken wish and one that does not exist answer their owner alike';
    assert not public.household_activity(home)::text ~ 'boots|Cookbook', 'Nothing about wishes reaches the activity list';

    -- Private ideas, and ones shown to the others.
    perform pg_temp.sign_in(ben);
    perform public.save_gift_idea(home, gen_random_uuid(), 0, ana, 'Film camera', 'Sintra', false, null);
    perform public.save_gift_idea(home, gen_random_uuid(), 0, ana, 'Ramen class', '', true, null);
    perform pg_temp.sign_in(cat);
    assert public.household_wishlists(home)::text like '%Ramen class%' and public.household_wishlists(home)::text not like '%Film camera%';
    perform pg_temp.sign_in(ana);
    assert public.household_wishlists(home) = untouched, 'Ideas for someone never reach them, shared or not';

    -- Too early to tell, then the owner says they have it.
    perform pg_temp.sign_in(ben);
    assert pg_temp.fails_with(format('select public.reveal_wish(%L, %L)', home, boots), 'wishlists.too_early');
    perform pg_temp.sign_in(ana);
    perform public.receive_wish(home, boots, true);
    assert not public.household_wishlists(home)::text like '%5000%';
    perform pg_temp.sign_in(ben);
    perform public.reveal_wish(home, boots);
    perform pg_temp.sign_in(ana);
    assert public.household_wishlists(home)::text like '%5000%', 'Once shown, the owner can say thank you';

    -- Hidden lists.
    perform public.save_wishlist_profile(home, 2, 29, 'both', array[cat]);
    assert pg_temp.fails_with(format('select public.save_wishlist_profile(%L, 2, 30, ''both'', ''{}'')', home), 'wishlists.invalid_birthday');
    perform pg_temp.sign_in(cat);
    assert not public.household_wishlists(home)::text like '%Cookbook%';
    assert not public.household_wishlists(home)::text like '%"hidden_from": ["%', 'Who a list is hidden from stays with its owner';
    assert pg_temp.fails_with(format('select public.claim_wish(%L, %L, null)', home, book), 'wishlists.not_found');

    -- A removed wish tells only the person who had taken it.
    perform pg_temp.sign_in(ana);
    perform public.delete_wish(home, book);
    assert not public.household_wishlists(home)::text like '%Cookbook%';
    assert not exists (select 1 from public.notifications), 'Its owner is told nothing';
    perform pg_temp.sign_in(ben);
    assert public.household_wishlists(home) -> 'wishes' @> jsonb_build_array(jsonb_build_object('id', book, 'removed', true));
    assert (select count(*) from public.notifications where event_key like 'wish-removed:%') = 1;
    perform public.release_wish(home, book);
    assert not public.household_wishlists(home)::text like '%Cookbook%';

    perform pg_temp.sign_in(outsider);
    assert pg_temp.fails_with(format('select public.household_wishlists(%L)', home), 'wishlists.access_denied');
end $$;

reset role;
-- Two weeks before someone's birthday, the others hear about it once. They do not.
update public.households set time_zone = zone.name from (
    select name from pg_timezone_names where extract(hour from now() at time zone name) between 10 and 20
        and name like 'Etc/GMT%' order by name limit 1) zone where id = current_setting('loom.test.home')::uuid;
update public.wishlist_profiles set birthday_month = extract(month from due.day), birthday_day = extract(day from due.day)
from (select (now() at time zone time_zone)::date + 14 as day from public.households
    where id = current_setting('loom.test.home')::uuid) due;
insert into public.wishlist_profiles(household_id, user_id, reminder)
values (current_setting('loom.test.home')::uuid, '00000000-0000-4000-8000-00000000f4a3', 'three_days');
select loom_private.queue_due_work();
select loom_private.queue_due_work();
do $$ begin
    assert (select array_agg(user_id) from public.notifications where event_key like 'birthday:%')
        = array['00000000-0000-4000-8000-00000000f4a2'::uuid], 'Only people who want the two-week notice get it, once';
    assert loom_private.birthday_in(2027, 2, 29) = date '2027-02-28' and loom_private.birthday_in(2028, 2, 29) = date '2028-02-29';
end $$;
rollback;
