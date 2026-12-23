begin;
insert into auth.users(id, email) select ('00000000-0000-4000-8000-0000000a' || lpad(n::text, 4, '0'))::uuid,
    'admin-test-' || n || '@example.test' from generate_series(1, 25) n;

create function pg_temp.act_as(n integer) returns void language sql as $$
    select set_config('request.jwt.claim.sub', '00000000-0000-4000-8000-0000000a' || lpad(n::text, 4, '0'), true);
$$;

-- Without an allowlist row nobody gets in, however they ask.
set role authenticated;
do $$
begin
    perform pg_temp.act_as(1);
    assert not public.is_app_admin(), 'Accounts are not administrators by default';
    begin perform public.admin_statistics(); raise exception 'statistics leaked';
    exception when others then assert sqlerrm = 'admin.access_denied', sqlerrm; end;
    begin perform public.admin_health(); raise exception 'health leaked';
    exception when others then assert sqlerrm = 'admin.access_denied', sqlerrm; end;
    begin insert into loom_private.app_admins(user_id) values (auth.uid()); raise exception 'self promotion';
    exception when insufficient_privilege then null; end;
    begin perform 1 from loom_private.app_admins; raise exception 'allowlist leaked';
    exception when insufficient_privilege then null; end;
    begin perform public.record_job_run('feeds', true); raise exception 'forged run';
    exception when insufficient_privilege then null; end;
end $$;
set role anon;
do $$
begin
    perform 1 from public.website_milestones;
    begin delete from public.website_milestones; raise exception 'anonymous edit';
    exception when insufficient_privilege then null; end;
    begin perform public.is_app_admin(); raise exception 'anonymous admin check';
    exception when insufficient_privilege then null; end;
    begin perform public.admin_statistics(); raise exception 'anonymous statistics';
    exception when insufficient_privilege then null; end;
    begin perform public.admin_health(); raise exception 'anonymous health';
    exception when insufficient_privilege then null; end;
end $$;
reset role;

do $$
declare
    base bigint;
    before jsonb;
    after jsonb;
    home uuid;
begin
    -- Milestones stay hidden until ten households exist, then round down.
    update public.household_members set active = false;
    for n in 1..9 loop
        perform pg_temp.act_as(n);
        perform public.create_household('Home ' || n, 'EUR', 'UTC');
    end loop;
    perform public.record_job_run('feeds', true);
    assert not exists(select 1 from public.website_milestones), 'Nine households stay private';
    perform pg_temp.act_as(10);
    home := public.create_household('Home 10', 'EUR', 'UTC');
    perform public.record_job_run('feeds', true);
    assert (select (households, people) = (10, 10) from public.website_milestones), 'Ten is the first milestone';
    for n in 11..19 loop
        perform pg_temp.act_as(n);
        perform public.create_household('Home ' || n, 'EUR', 'UTC');
    end loop;
    perform public.record_job_run('feeds', true);
    assert (select (households, people) = (10, 10) from public.website_milestones), 'Nineteen rounds down to ten';
    assert (select array_agg(loom_private.milestone(n) order by n) from unnest(array[99, 100, 149, 999, 1000, 9999, 12345]) n)
        = array[90, 100, 100, 950, 1000, 9500, 10000]::bigint[], 'Milestones only round down';

    insert into loom_private.app_admins(user_id) values ('00000000-0000-4000-8000-0000000a0010');
    perform pg_temp.act_as(10);
    assert public.is_app_admin();
    before := public.admin_statistics();
    assert (before->>'households')::int = 19 and (before->>'household_members')::int = 19, before::text;
    assert jsonb_array_length(before->'weekly_households') = 12, 'Twelve weeks';
    assert before->'weekly_households'->11 = before->'households', 'The last week is today';
    assert (before->'households_using'->>'shopping')::int = 0;

    perform public.save_shopping_item(home, gen_random_uuid(),
        (select id from public.shopping_lists where household_id = home limit 1), 'Milk', '', 'Other', false, false, false, 0);
    insert into auth.sessions(id, user_id, created_at, refreshed_at) values
        (gen_random_uuid(), '00000000-0000-4000-8000-0000000a0010', now() - interval '60 days', now() at time zone 'UTC'),
        (gen_random_uuid(), '00000000-0000-4000-8000-0000000a0010', now(), null),
        (gen_random_uuid(), '00000000-0000-4000-8000-0000000a0011', now() - interval '60 days', (now() - interval '8 days') at time zone 'UTC');
    after := public.admin_statistics();
    assert (after->'households_using'->>'shopping')::int = 1, 'One household used shopping';
    assert (after->>'active_people')::int = (before->>'active_people')::int + 1, 'Two sessions are one person; old ones do not count';

    after := public.admin_health();
    assert after->'household_job' = 'null' and after->'feed_job'->'succeeded' = 'true', 'Only the feed job has run';
    base := (after->'feeds'->>'failing')::bigint;
    perform public.record_job_run('household', true);
    perform public.record_job_run('household', false);
    insert into public.feed_subscriptions(id, household_id, url, created_by, last_error)
    values (gen_random_uuid(), home, 'https://example.test/admin.xml', '00000000-0000-4000-8000-0000000a0010', 'Down');
    insert into loom_private.picture_deletions(object_path, available_at) values ('profiles/late', now() - interval '2 hours');
    after := public.admin_health();
    assert after->'household_job'->'succeeded' = 'false', 'The latest run wins';
    assert (after->'feeds'->>'failing')::bigint = base + 1;
    assert (after->>'refused_devices')::int = 0;
    insert into public.notification_preferences(user_id, enabled) values ('00000000-0000-4000-8000-0000000a0010', true)
        on conflict (user_id) do update set enabled = true;
    insert into public.push_devices(id, user_id, token, platform, updated_at) values
        ('00000000-0000-4000-8000-0000000a00d1', '00000000-0000-4000-8000-0000000a0010', repeat('admin-token-', 4), 'apns', now());
    insert into public.notifications(id, user_id, household_id, title, body, event_key) values
        ('00000000-0000-4000-8000-0000000a00e1', '00000000-0000-4000-8000-0000000a0010', home, 'Admin', 'Admin', 'admin-test'),
        ('00000000-0000-4000-8000-0000000a00e2', '00000000-0000-4000-8000-0000000a0010', home, 'Admin', 'Admin', 'admin-test-2');
    base := (after->'notifications'->>'failed')::bigint;
    insert into loom_private.notification_deliveries(id, notification_id, device_id, status, last_error) values
        ('00000000-0000-4000-8000-0000000a00f1', '00000000-0000-4000-8000-0000000a00e1',
            '00000000-0000-4000-8000-0000000a00d1', 'dead', 'No longer authorized or superseded');
    assert (public.admin_health()->'notifications'->>'failed')::bigint = base, 'A cancelled reminder did not fail';
    update loom_private.notification_deliveries set last_error = 'Timed out' where id = '00000000-0000-4000-8000-0000000a00f1';
    assert (public.admin_health()->'notifications'->>'failed')::bigint = base + 1, 'Eight failed attempts did';
    insert into loom_private.notification_deliveries(id, notification_id, device_id, status) values
        ('00000000-0000-4000-8000-0000000a00f2', '00000000-0000-4000-8000-0000000a00e2',
            '00000000-0000-4000-8000-0000000a00d1', 'sending');
    perform loom_private.finish_notification_delivery('00000000-0000-4000-8000-0000000a00f2', 'dead', 'BadDeviceToken');
    assert not exists(select 1 from public.push_devices where id = '00000000-0000-4000-8000-0000000a00d1');
    after := public.admin_health();
    assert (after->>'refused_devices')::int = 1, 'A refused device is still counted once it is gone';
    assert (after->>'refusing_services')::int = 0, 'One phone losing the app is not an outage';
    insert into loom_private.push_refusals(platform) values ('apns'), ('apns');
    insert into public.push_devices(id, user_id, token, platform, updated_at) values
        ('00000000-0000-4000-8000-0000000a00d2', '00000000-0000-4000-8000-0000000a0010', repeat('admin-token-', 5), 'fcm', now());
    insert into loom_private.notification_deliveries(notification_id, device_id, status) values
        ('00000000-0000-4000-8000-0000000a00e1', '00000000-0000-4000-8000-0000000a00d2', 'sent');
    assert (public.admin_health()->>'refusing_services')::int = 1, 'Every iPhone refused shows even while Android works';
    assert (after->>'late_photo_deletions')::int >= 1 and (after->>'database_bytes')::bigint > 0;
    assert (public.admin_statistics()::text || after::text) !~ '(Home 1|Milk|example\.test|0000000a)', 'Only totals leave the database';
end $$;
rollback;
