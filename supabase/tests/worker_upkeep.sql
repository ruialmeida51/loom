-- What the minute worker leaves alone, and what it clears away.
begin;
insert into auth.users(id, email) values ('00000000-0000-4000-8000-00000000fb01', 'upkeep@example.test');
set role authenticated;
set request.jwt.claim.sub = '00000000-0000-4000-8000-00000000fb01';
-- The furthest ahead a home's date can be.
select set_config('loom.test.home', public.create_household('Upkeep home', 'EUR', 'Pacific/Kiritimati')::text, true);
do $$
declare
    home uuid := current_setting('loom.test.home')::uuid;
    today date := (now() at time zone 'Pacific/Kiritimati')::date;
begin
    perform public.save_account_expense('00000000-0000-4000-8000-00000000fb11', home, home, 'Rent', 1000, auth.uid(),
        'Bills', today, true, jsonb_build_object(auth.uid()::text, 1000), 0, 'equal', '{}');
    perform public.save_account_expense('00000000-0000-4000-8000-00000000fb12', home, home, 'Water', 1000, auth.uid(),
        'Bills', today, true, jsonb_build_object(auth.uid()::text, 1000), 0, 'equal', '{}');
end $$;
reset role;
update public.recurring_expenses set next_on = (now() at time zone 'Pacific/Kiritimati')::date where title = 'Rent';
update public.recurring_expenses set next_on = (now() at time zone 'Pacific/Kiritimati')::date + 1 where title = 'Water';
create temporary table before_work as select id, ctid::text as place, version from public.recurring_expenses;
select loom_private.queue_due_work();
do $$ begin
    assert (select r.next_on > (now() at time zone 'Pacific/Kiritimati')::date + 1 from public.recurring_expenses r where title = 'Rent'),
        'A bill due today at home is booked';
    assert (select r.ctid::text = b.place and r.version = b.version from public.recurring_expenses r join before_work b using (id)
        where title = 'Water'), 'A bill that is not due is not even rewritten';
end $$;

insert into public.push_devices(id, user_id, token, platform, updated_at)
values ('00000000-0000-4000-8000-00000000fb21', '00000000-0000-4000-8000-00000000fb01', 'token-of-upkeep', 'fcm', now() - interval '90 days');
insert into public.notifications(id, household_id, user_id, event_key, title, body, created_at)
select gen_random_uuid(), current_setting('loom.test.home')::uuid, '00000000-0000-4000-8000-00000000fb01',
    'upkeep:' || n, 'Title', 'Body', now() - interval '29 days' - n * interval '1 day'
from generate_series(0, 510) as n;
insert into public.notifications(household_id, user_id, event_key, title, body, created_at)
values (current_setting('loom.test.home')::uuid, '00000000-0000-4000-8000-00000000fb01', 'wish-removed:' || gen_random_uuid(),
    'Title', 'Body', now() - interval '2 years');
insert into loom_private.notification_deliveries(notification_id, device_id, status)
select id, '00000000-0000-4000-8000-00000000fb21', 'sent' from public.notifications where event_key like 'upkeep:%';
do $$ begin
    perform public.claim_notification_deliveries(1);
    assert (select count(*) from public.notifications where event_key like 'upkeep:%') = 11, 'Only so many go at a time, the oldest first';
    perform public.claim_notification_deliveries(1);
    assert (select array_agg(event_key order by created_at desc) from public.notifications where event_key like 'upkeep:%')
        = array['upkeep:0', 'upkeep:1'], 'Thirty days are kept';
    assert (select count(*) from public.notifications where event_key like 'wish-removed:%') = 1,
        'A removed wish is remembered, or hiding the list later would say so again';
    assert (select count(*) from loom_private.notification_deliveries d join public.notifications n on n.id = d.notification_id
        where n.event_key like 'upkeep:%') = 2, 'Their deliveries go too';
    assert (select count(*) from loom_private.notification_deliveries where status = 'sent') = 2, 'No delivery is left without its notification';
end $$;

-- Each lookup has an index it can use.
set local enable_seqscan = off;
do $$
declare plan text; wanted record;
begin
    for wanted in select * from (values
        ('select 1 from public.notifications where created_at > now() - interval ''1 day''', 'notifications_created_idx'),
        ('select 1 from public.profiles where avatar_path = ''a''', 'profiles_avatar_path_idx'),
        ('select 1 from public.households where image_path = ''a''', 'households_image_path_idx')
    ) as w(query, index_name) loop
        execute 'explain (format json) ' || wanted.query into plan;
        assert plan like '%' || wanted.index_name || '%', 'Not used: ' || wanted.index_name;
    end loop;
end $$;
rollback;
