begin;

-- System monitoring for Loom's own administrators, and the rounded totals shown on the website.
-- Everything here returns counts. No function returns a name, an identifier or household content,
-- and there is no way to look up one person or one household.

-- Rows are added by hand in the SQL editor (see docs/backend.md). No API role can read or change it.
create table loom_private.app_admins (
    user_id uuid primary key references auth.users(id) on delete cascade,
    created_at timestamptz not null default now()
);
alter table loom_private.app_admins enable row level security;
revoke all on loom_private.app_admins from public, anon, authenticated, service_role;

create function loom_private.is_app_admin() returns boolean
language sql stable security definer set search_path = '' as $$
    select auth.uid() is not null and exists(
        select 1 from loom_private.app_admins where user_id = (select auth.uid())
    );
$$;

-- The scheduled functions record each run, so a silent failure is visible.
create table loom_private.job_runs (
    job text primary key check (job in ('household', 'feeds')),
    finished_at timestamptz not null,
    succeeded boolean not null
);
alter table loom_private.job_runs enable row level security;
revoke all on loom_private.job_runs from public, anon, authenticated, service_role;

-- Apple or Google refusing a device deletes it together with its deliveries. Only the service and
-- the moment are kept here, so that refusing every device cannot pass for a quiet day.
create table loom_private.push_refusals (
    id bigint generated always as identity primary key,
    platform text not null check (platform in ('fcm', 'apns')),
    refused_at timestamptz not null default now()
);
alter table loom_private.push_refusals enable row level security;
revoke all on loom_private.push_refusals from public, anon, authenticated, service_role;

create or replace function loom_private.finish_notification_delivery(
    p_id uuid, p_result text, p_error text default null
) returns void language plpgsql security definer set search_path = '' as $$
declare refused_platform text;
begin
    if p_result not in ('sent', 'retry', 'dead') then raise exception 'Invalid result.'; end if;
    update loom_private.notification_deliveries set
        status = case when p_result = 'sent' then 'sent' when p_result = 'dead' or attempts >= 8 then 'dead' else 'pending' end,
        lease_until = null, last_error = left(p_error, 300),
        next_attempt_at = now() + make_interval(secs => least(3600, (power(2, attempts) * 15)::integer))
    where id = p_id and status = 'sending';
    if p_result = 'dead' then
        delete from public.push_devices d using loom_private.notification_deliveries delivery
        where delivery.id = p_id and d.id = delivery.device_id returning d.platform into refused_platform;
        if found then insert into loom_private.push_refusals(platform) values (refused_platform); end if;
        delete from loom_private.push_refusals where refused_at < now() - interval '7 days';
    end if;
end;
$$;

-- A household counts while someone is in it, and a person counts while they are in one.
create view loom_private.active_households as
select distinct household_id from public.household_members where active;
revoke all on loom_private.active_households from public, anon, authenticated, service_role;

create function loom_private.admin_statistics() returns jsonb
language plpgsql stable security definer set search_path = '' as $$
declare
    thirty_days_ago timestamptz := now() - interval '30 days';
    households bigint;
begin
    if not loom_private.is_app_admin() then raise exception 'admin.access_denied'; end if;
    select count(*) into households from loom_private.active_households;
    return jsonb_build_object(
        -- Every account, including those not in a household yet.
        'people', (select count(*) from public.profiles),
        'new_people', (select count(*) from public.profiles where created_at >= thirty_days_ago),
        -- The app refreshes its session when it opens, so this needs no activity tracking.
        'active_people', (
            select count(distinct user_id) from auth.sessions
            where coalesce(refreshed_at at time zone 'UTC', created_at) >= now() - interval '7 days'
        ),
        'households', households,
        'new_households', (
            select count(*) from public.households h
            join loom_private.active_households a on a.household_id = h.id where h.created_at >= thirty_days_ago
        ),
        'household_members', (select count(*) from public.household_members where active),
        -- Today's households by when they were created: one that emptied leaves every week.
        'weekly_households', (
            select jsonb_agg((
                select count(*) from public.households h
                join loom_private.active_households a on a.household_id = h.id
                where h.created_at <= now() - make_interval(weeks => week)
            ) order by week desc) from generate_series(0, 11) as week
        ),
        'households_using', jsonb_build_object(
            'shopping', (select count(*) from loom_private.active_households a where exists(
                select 1 from public.shopping_items i
                where i.household_id = a.household_id and i.created_at >= thirty_days_ago)),
            'money', (select count(*) from loom_private.active_households a where exists(
                select 1 from public.expenses e
                where e.household_id = a.household_id and e.created_at >= thirty_days_ago)),
            'tasks', (select count(*) from loom_private.active_households a where exists(
                select 1 from public.tasks t
                where t.household_id = a.household_id and t.created_at >= thirty_days_ago) or exists(
                select 1 from public.task_completions c
                where c.household_id = a.household_id and c.completed_at >= thirty_days_ago))
        )
    );
end;
$$;

create function loom_private.admin_health() returns jsonb
language plpgsql stable security definer set search_path = '' as $$
declare a_day_ago timestamptz := now() - interval '24 hours';
begin
    if not loom_private.is_app_admin() then raise exception 'admin.access_denied'; end if;
    return jsonb_build_object(
        'checked_at', now(),
        'household_job', (select jsonb_build_object('finished_at', finished_at, 'succeeded', succeeded)
            from loom_private.job_runs where job = 'household'),
        'feed_job', (select jsonb_build_object('finished_at', finished_at, 'succeeded', succeeded)
            from loom_private.job_runs where job = 'feeds'),
        'notifications', (
            select jsonb_build_object(
                'sent', count(*) filter (where d.status = 'sent' and n.created_at >= a_day_ago),
                -- Cancelled on purpose, because the reminder moved or the person left, is not a failure.
                'failed', count(*) filter (where d.status = 'dead' and n.created_at >= a_day_ago
                    and d.last_error is distinct from 'No longer authorized or superseded'),
                'late', count(*) filter (where d.status in ('pending', 'sending')
                    and n.created_at < now() - interval '15 minutes'))
            from loom_private.notification_deliveries d
            join public.notifications n on n.id = d.notification_id
        ),
        'refused_devices', (select count(*) from loom_private.push_refusals where refused_at >= a_day_ago),
        -- Deleting the app gets a phone refused too, so it takes a few, and more than were reached.
        'refusing_services', (
            select count(*) from (
                select platform, count(*) as phones from loom_private.push_refusals
                where refused_at >= a_day_ago group by platform
            ) refused
            where refused.phones >= 3 and refused.phones > (
                select count(distinct device.id) from public.push_devices device
                join loom_private.notification_deliveries d on d.device_id = device.id
                join public.notifications n on n.id = d.notification_id
                where device.platform = refused.platform and d.status = 'sent' and n.created_at >= a_day_ago)
        ),
        'feeds', (select jsonb_build_object('total', count(*),
            'failing', count(*) filter (where last_error is not null)) from public.feed_subscriptions),
        'late_photo_deletions', (
            select count(*) from (
                select available_at from loom_private.picture_deletions
                union all select available_at from loom_private.receipt_deletions
            ) waiting where available_at < now() - interval '1 hour'
        ),
        'database_bytes', pg_catalog.pg_database_size(pg_catalog.current_database()),
        'storage_bytes', (select coalesce(sum((metadata->>'size')::bigint), 0) from storage.objects)
    );
end;
$$;

-- Rounds down to a round number, so the website never shows an exact or fast-changing total.
create function loom_private.milestone(p_count bigint) returns bigint
language sql immutable set search_path = '' as $$
    select p_count - p_count % case
        when p_count < 100 then 10
        when p_count < 1000 then 50
        when p_count < 10000 then 500
        else 5000
    end;
$$;

-- The website build reads this without signing in. It only ever holds rounded totals, and it is
-- empty below ten households.
create table public.website_milestones (
    singleton boolean primary key default true check (singleton),
    households bigint not null,
    people bigint not null
);
alter table public.website_milestones enable row level security;
create policy website_milestones_read on public.website_milestones for select to anon, authenticated using (true);
revoke all on public.website_milestones from public, anon, authenticated, service_role;
grant select on public.website_milestones to anon, authenticated;

create function loom_private.refresh_website_milestones() returns void
language plpgsql security definer set search_path = '' as $$
declare
    v_households bigint;
    v_people bigint;
begin
    -- The same rule as active_households, counting its people in the same read.
    select count(distinct household_id), count(distinct user_id) into v_households, v_people
    from public.household_members where active;
    if v_households < 10 then
        delete from public.website_milestones where singleton;
        return;
    end if;
    insert into public.website_milestones(households, people)
    values (loom_private.milestone(v_households), loom_private.milestone(v_people))
    on conflict (singleton) do update set households = excluded.households, people = excluded.people;
end;
$$;

create function loom_private.record_job_run(p_job text, p_succeeded boolean) returns void
language plpgsql security definer set search_path = '' as $$
begin
    insert into loom_private.job_runs(job, finished_at, succeeded) values (p_job, now(), p_succeeded)
    on conflict (job) do update set finished_at = excluded.finished_at, succeeded = excluded.succeeded;
    -- Twice an hour is plenty for a rounded number.
    if p_job = 'feeds' then perform loom_private.refresh_website_milestones(); end if;
end;
$$;

create function public.is_app_admin() returns boolean
language sql stable security invoker set search_path = '' as $$ select loom_private.is_app_admin(); $$;
create function public.admin_statistics() returns jsonb
language sql stable security invoker set search_path = '' as $$ select loom_private.admin_statistics(); $$;
create function public.admin_health() returns jsonb
language sql stable security invoker set search_path = '' as $$ select loom_private.admin_health(); $$;
create function public.record_job_run(p_job text, p_succeeded boolean) returns void
language sql security invoker set search_path = '' as $$ select loom_private.record_job_run(p_job, p_succeeded); $$;

revoke all on function loom_private.milestone(bigint), loom_private.refresh_website_milestones() from public, anon, authenticated, service_role;
revoke all on function loom_private.is_app_admin(), loom_private.admin_statistics(), loom_private.admin_health(),
    public.is_app_admin(), public.admin_statistics(), public.admin_health() from public, anon, service_role;
revoke all on function loom_private.record_job_run(text, boolean), public.record_job_run(text, boolean)
    from public, anon, authenticated;
grant execute on function loom_private.is_app_admin(), loom_private.admin_statistics(), loom_private.admin_health(),
    public.is_app_admin(), public.admin_statistics(), public.admin_health() to authenticated;
grant execute on function loom_private.record_job_run(text, boolean), public.record_job_run(text, boolean) to service_role;

commit;
