begin;

-- Every lock below is on a small table; rather give up and be run again than hold the app up.
set local lock_timeout = '10s';

-- Push: a phone's token belongs to whoever is signed in on it now. It stayed with the person before
-- when they never signed out, so theirs is taken over instead of refusing the next one.
create or replace function loom_private.register_push_device(p_device_id uuid, p_token text, p_platform text)
returns void language plpgsql security definer set search_path = '' as $$
begin
    if auth.uid() is null then raise exception 'Please sign in.'; end if;
    if exists(select 1 from public.push_devices where id=p_device_id and user_id<>auth.uid()) then raise exception 'Device access denied.'; end if;
    delete from public.push_devices where token=p_token and id<>p_device_id;
    insert into public.push_devices(id,user_id,token,platform) values(p_device_id,auth.uid(),p_token,p_platform)
    on conflict(id) do update set token=excluded.token,platform=excluded.platform,updated_at=now();
    insert into public.notification_preferences(user_id,enabled) values(auth.uid(),true) on conflict(user_id) do update set enabled=true;
end;
$$;

-- Removing a guest pauses their bills, so resuming one must not charge them again. Former members
-- are different: their bills may go on.
create or replace function loom_private.control_recurring_expense(p_household_id uuid, p_id uuid, p_action text, p_version bigint)
returns public.recurring_expenses language plpgsql security definer set search_path = '' as $$
declare row public.recurring_expenses; v_today date; v_candidate date;
begin
    perform 1 from public.households where id = p_household_id for update;
    if auth.uid() is null or not loom_private.is_member(p_household_id) then raise exception 'expenses.message_household_access_denied'; end if;
    select * into row from public.recurring_expenses where id=p_id and household_id=p_household_id for update;
    if not found or row.deleted_at is not null then raise exception 'expenses.message_this_recurring_expense_no_longer_exists'; end if;
    if auth.uid() not in(row.created_by,row.paid_by) and not loom_private.is_owner(p_household_id) then raise exception 'expenses.message_only_the_payer_creator_or_household_owner_can_manage'; end if;
    if p_action is null or p_action not in('pause','resume','cancel') or p_version is null then raise exception 'expenses.message_choose_a_valid_schedule_action'; end if;
    if p_action='cancel' and row.cancelled_at is not null or p_action='pause' and not row.active and row.cancelled_at is null or p_action='resume' and row.active then return row; end if;
    if row.cancelled_at is not null then raise exception 'expenses.message_a_cancelled_schedule_cannot_be_resumed'; end if;
    if row.version<>p_version then raise exception 'expenses.message_this_schedule_changed_refresh_and_try_again'; end if;
    if p_action='resume' and exists(select 1 from public.expense_accounts where id=row.account_id and archived) then raise exception 'expenses.account_archived'; end if;
    if p_action='resume' and exists(
        select 1 from public.expense_account_guests g
        where g.account_id=row.account_id and g.removed_at is not null
            and (g.id=row.paid_by or row.shares ? g.id::text)
    ) then raise exception 'expenses.message_all_participants_must_be_current_household_members'; end if;
    if p_action='resume' then
        select (now() at time zone time_zone)::date into v_today from public.households where id=p_household_id;
        if row.next_on<=v_today then
            v_candidate:=date_trunc('month',v_today)::date + least(row.anchor_day,extract(day from date_trunc('month',v_today)+interval '1 month - 1 day')::integer)-1;
            row.next_on:=case when v_candidate>v_today then v_candidate else loom_private.next_month_date(v_today,row.anchor_day) end;
        end if;
    end if;
    update public.recurring_expenses set active=(p_action='resume'),cancelled_at=case when p_action='cancel' then now() else null end,next_on=row.next_on where id=p_id returning * into row;
    return row;
end;
$$;

-- These four locked the list, the items or the account before the household, and others the other way
-- round, so two people writing at once could each wait for the other. Now they start with the household.
create or replace function loom_private.insert_shopping_item_after(p_household_id uuid, p_item jsonb, p_after_id uuid)
returns setof public.shopping_items language plpgsql security definer set search_path = '' as $$
declare
    v_id uuid := (p_item->>'id')::uuid;
    v_list uuid := (p_item->>'list_id')::uuid;
    v_parent uuid;
    anchor public.shopping_items;
    inserted public.shopping_items;
begin
    perform 1 from public.households where id = p_household_id for update;
    if auth.uid() is null or not loom_private.is_member(p_household_id) then
        raise exception 'shopping.message_household_access_denied';
    end if;
    if v_id is null or v_list is null then raise exception 'shopping.invalid_group'; end if;
    select * into inserted from public.shopping_items where id = v_id;
    if found then
        if inserted.household_id <> p_household_id then
            raise exception 'shopping.message_household_access_denied';
        end if;
        return next inserted;
        return;
    end if;
    select * into anchor from public.shopping_items
    where id = p_after_id and household_id = p_household_id and list_id = v_list and not removed;
    inserted := loom_private.save_shopping_item(p_household_id, v_id, v_list, p_item->>'name',
        coalesce(p_item->>'quantity', ''), coalesce(p_item->>'category', 'Other'), false, false, false, 0);
    if anchor.id is null then
        return next inserted;
        return;
    end if;
    v_parent := coalesce(anchor.parent_id, case when exists(
        select 1 from public.shopping_items c where c.parent_id = anchor.id and not c.removed
    ) then anchor.id end);
    if v_parent is not null then
        update public.shopping_items set parent_id = v_parent where id = v_id returning * into inserted;
    end if;
    perform set_config('loom.shopping_reposition', 'on', true);
    update public.shopping_items set position = anchor.position + 1 where id = v_id returning * into inserted;
    return next inserted;
    return query update public.shopping_items set position = position + 1
        where household_id = p_household_id and list_id = v_list and position > anchor.position and id <> v_id
        returning *;
    perform set_config('loom.shopping_reposition', 'off', true);
    -- Later appends must stay after every shifted row.
    perform setval('loom_private.shopping_item_position', greatest(
        (select last_value from loom_private.shopping_item_position),
        (select max(position) from public.shopping_items)));
end;
$$;

create or replace function loom_private.reorder_shopping_items(p_household_id uuid, p_list_id uuid, p_ids uuid[])
returns setof public.shopping_items language plpgsql security definer set search_path = '' as $$
begin
    -- Moves and insertions share this lock, so they cannot interleave.
    perform 1 from public.households where id = p_household_id for update;
    if auth.uid() is null or not loom_private.is_member(p_household_id) then
        raise exception 'shopping.message_household_access_denied';
    end if;
    if p_ids is null or cardinality(p_ids) > 1000 then raise exception 'shopping.invalid_reposition'; end if;
    perform 1 from public.shopping_lists where id = p_list_id and household_id = p_household_id;
    if not found then raise exception 'shopping.message_household_access_denied'; end if;
    -- Tells the table's triggers that only positions change, so versions stay as they are.
    perform set_config('loom.shopping_reposition', 'on', true);
    return query
        with wanted as (
            select id, min(place) as place from unnest(p_ids) with ordinality as given(id, place) group by id
        ), rows as (
            select item.id, item.position,
                row_number() over (order by wanted.place) as wanted_rank,
                row_number() over (order by item.position, item.id) as current_rank
            from public.shopping_items item join wanted on wanted.id = item.id
            where item.household_id = p_household_id and item.list_id = p_list_id and not item.removed
        )
        update public.shopping_items item set position = slot.position
        from rows moved join rows slot on slot.current_rank = moved.wanted_rank
        where item.id = moved.id and item.position <> slot.position
        returning item.*;
    perform set_config('loom.shopping_reposition', 'off', true);
end;
$$;

create or replace function loom_private.save_account_guest(p_household_id uuid, p_account_id uuid, p_id uuid, p_name text, p_version bigint)
returns public.expense_account_guests language plpgsql security definer set search_path = '' as $$
declare existing public.expense_account_guests; account public.expense_accounts; result public.expense_account_guests;
begin
    perform 1 from public.households where id = p_household_id for update;
    if auth.uid() is null or not loom_private.is_member(p_household_id) or not exists(
        select 1 from public.expense_account_members where account_id = p_account_id and user_id = auth.uid()
    ) then raise exception 'expenses.account_access_denied'; end if;
    select * into account from public.expense_accounts where id = p_account_id and household_id = p_household_id for update;
    if not found then raise exception 'expenses.account_access_denied'; end if;
    if account.archived then raise exception 'expenses.account_archived'; end if;
    if account.is_default then raise exception 'expenses.guests_not_on_everyday'; end if;
    if p_name is null or length(trim(p_name)) not between 1 and 40 then raise exception 'expenses.invalid_guest_name'; end if;
    select * into existing from public.expense_account_guests where id = p_id for update;
    if found then
        if existing.account_id <> p_account_id or existing.removed_at is not null then raise exception 'expenses.record_changed'; end if;
        if existing.name = trim(p_name) then return existing; end if;
        if existing.version <> p_version then raise exception 'expenses.record_changed'; end if;
        update public.expense_account_guests set name = trim(p_name), version = version + 1 where id = p_id returning * into result;
        return result;
    end if;
    if p_version <> 0 then raise exception 'expenses.record_changed'; end if;
    if not loom_private.feature_enabled(p_household_id, 'account_guests') then raise exception 'features.unavailable'; end if;
    if (select count(*) from public.expense_account_guests where account_id = p_account_id and removed_at is null) >= 20 then
        raise exception 'expenses.guest_limit';
    end if;
    insert into public.expense_account_guests(id, account_id, household_id, name, created_by)
    values (p_id, p_account_id, p_household_id, trim(p_name), auth.uid()) returning * into result;
    return result;
end;
$$;

create or replace function loom_private.remove_account_guest(p_household_id uuid, p_account_id uuid, p_id uuid, p_version bigint)
returns void language plpgsql security definer set search_path = '' as $$
declare existing public.expense_account_guests;
begin
    perform 1 from public.households where id = p_household_id for update;
    if auth.uid() is null or not loom_private.is_member(p_household_id) or not exists(
        select 1 from public.expense_account_members where account_id = p_account_id and user_id = auth.uid()
    ) then raise exception 'expenses.account_access_denied'; end if;
    perform 1 from public.expense_accounts where id = p_account_id and household_id = p_household_id for update;
    select * into existing from public.expense_account_guests where id = p_id and account_id = p_account_id for update;
    if not found then raise exception 'expenses.record_changed'; end if;
    if existing.removed_at is not null then return; end if;
    if existing.version <> p_version then raise exception 'expenses.record_changed'; end if;
    if coalesce((select sum(delta_minor) from public.account_ledger_entries
        where account_id = p_account_id and user_id = p_id), 0) <> 0 then
        raise exception 'expenses.guest_has_balance';
    end if;
    update public.expense_account_guests set removed_at = now(), version = version + 1 where id = p_id;
    update public.recurring_expenses set active = false, version = version + 1
        where account_id = p_account_id and active and (paid_by = p_id or shares ? p_id::text);
end;
$$;

-- The minute worker locked every household with an active bill, and rewrote the bill, due or not.
create or replace function loom_private.queue_ledger_work()
returns void language plpgsql security definer set search_path = '' as $$
declare rule public.recurring_expenses; household public.households; v_today date; v_expense uuid; v_month date; v_loops integer;
begin
    -- An assigned task reminds only the person whose turn it is, unless they have left.
    insert into public.notifications(household_id,user_id,event_key,title,body,data)
    select r.household_id,m.user_id,'reminder:'||r.id||':'||r.due_at,
           case when r.assignee_id=m.user_id then 'It’s your turn' else 'A gentle reminder' end,
           'Something needs a little attention at home.',
           jsonb_build_object('route','reminders','household_id',r.household_id,'reminder_id',r.id,'due_at',r.due_at)
    from public.tasks r join public.household_members m on m.household_id=r.household_id and m.active
    where r.due_at is not null and r.notification_enabled
        and not r.completed and r.due_at<=now() and r.due_at>now()-interval '24 hours'
        and (r.assignee_id is null or r.assignee_id=m.user_id or not exists(
            select 1 from public.household_members a
            where a.household_id=r.household_id and a.user_id=r.assignee_id and a.active))
    on conflict(user_id,event_key) do nothing;

    for rule in select r.* from public.recurring_expenses r join public.households h on h.id=r.household_id
        where r.active and r.deleted_at is null
            -- No time zone is further ahead than this, and unlike the home's own date it can use the index.
            and r.next_on<=(now() at time zone 'UTC')::date+1
            and r.next_on<=(now() at time zone h.time_zone)::date
        order by r.household_id, r.next_on loop
        perform 1 from public.households where id = rule.household_id for update skip locked;
        if not found then continue; end if;
        select * into rule from public.recurring_expenses where id = rule.id for update skip locked;
        if not found or not rule.active or rule.deleted_at is not null then continue; end if;
        select * into household from public.households where id=rule.household_id;
        v_today:=(now() at time zone household.time_zone)::date;
        if exists(select 1 from public.expense_accounts where id=rule.account_id and archived) then
            update public.recurring_expenses set active=false where id=rule.id;
            continue;
        end if;
        v_loops:=0;
        while rule.next_on<=v_today and v_loops<24 loop
            v_expense:=gen_random_uuid();
            insert into public.expenses(id,household_id,account_id,title,amount_minor,paid_by,category,occurred_on,recurring_rule_id,created_by,split_method,split_values)
            values(v_expense,rule.household_id,rule.account_id,rule.title,rule.amount_minor,rule.paid_by,rule.category,rule.next_on,rule.id,rule.created_by,rule.split_method,rule.split_values)
            on conflict(recurring_rule_id,occurred_on) do nothing;
            if found then
                insert into public.expense_shares(expense_id,household_id,user_id,amount_minor)
                select v_expense,rule.household_id,key::uuid,value::text::bigint from jsonb_each(rule.shares);
                insert into public.notifications(household_id,user_id,event_key,title,body,data)
                select rule.household_id,m.user_id,'expense:'||v_expense,'A recurring bill was added','Your household’s recurring bill is ready to review.',jsonb_build_object('route','money','household_id',rule.household_id,'account_id',rule.account_id)
                from public.expense_account_members am
                join public.household_members m on m.household_id=am.household_id and m.user_id=am.user_id and m.active
                where am.account_id=rule.account_id
                on conflict(user_id,event_key) do nothing;
            end if;
            rule.next_on:=loom_private.next_month_date(rule.next_on,rule.anchor_day);
            v_loops:=v_loops+1;
        end loop;
        update public.recurring_expenses set next_on=rule.next_on where id=rule.id;
    end loop;

    for household in select * from public.households loop
        v_month:=(date_trunc('month',now() at time zone household.time_zone)-interval '1 month')::date;
        if household.created_at::date>=(v_month+interval '1 month')::date then continue; end if;
        insert into loom_private.statement_runs(household_id,month) values(household.id,v_month) on conflict do nothing;
        if found then
            perform loom_private.snapshot_month(household.id,v_month);
            insert into public.notifications(household_id,user_id,event_key,title,body,data)
            select household.id,m.user_id,'statement:'||household.id||':'||v_month,'Your monthly statement is ready','A little perspective on the month you shared.',jsonb_build_object('route','insights','household_id',household.id,'account_id',household.id)
            from public.household_members m where m.household_id=household.id and m.active on conflict(user_id,event_key) do nothing;
        end if;
    end loop;
end;
$$;

create index notifications_created_idx on public.notifications(created_at);

-- Nothing shows a notification after a day. Its event key keeps the same news from being sent twice,
-- and only that of a removed wish can come up again after a month: when its owner hides their list.
create or replace function loom_private.claim_notification_deliveries(p_limit integer default 50)
returns table(delivery_id uuid, device_id uuid, token text, platform text, notification_id uuid, title text, body text, data jsonb) language plpgsql security definer set search_path = '' as $$
begin
    perform loom_private.queue_due_work();
    insert into loom_private.notification_deliveries(notification_id,device_id)
    select n.id,d.id from public.notifications n join public.push_devices d on d.user_id=n.user_id
    join public.notification_preferences p on p.user_id=n.user_id and p.enabled
    join public.household_members m on m.user_id=n.user_id and m.household_id=n.household_id and m.active
    where n.created_at>now()-interval '24 hours' and d.updated_at<=n.created_at
    on conflict do nothing;

    -- Permission changes and rescheduled reminders are checked again immediately before delivery.
    update loom_private.notification_deliveries delivery set status='dead',last_error='No longer authorized or superseded'
    from public.notifications n,public.push_devices d
    where delivery.notification_id=n.id and delivery.device_id=d.id and delivery.status in('pending','sending') and (
        not exists(select 1 from public.household_members m where m.household_id=n.household_id and m.user_id=n.user_id and m.active)
        or not exists(select 1 from public.notification_preferences p where p.user_id=n.user_id and p.enabled)
        or (n.data ? 'reminder_id' and not exists(select 1 from public.reminders r where r.id=(n.data->>'reminder_id')::uuid and not r.completed and r.due_at=(n.data->>'due_at')::timestamptz))
    );
    return query with candidates as (
        select d.id from loom_private.notification_deliveries d
        where ((d.status='pending' and d.next_attempt_at<=now()) or (d.status='sending' and d.lease_until<now())) and d.attempts<8
        order by d.next_attempt_at for update skip locked limit greatest(1,least(p_limit,100))
    ),claimed as (
        update loom_private.notification_deliveries d set status='sending',lease_until=now()+interval '5 minutes',attempts=d.attempts+1
        from candidates c where c.id=d.id returning d.*
    )select c.id,d.id,d.token,d.platform,n.id,n.title,n.body,n.data
    from claimed c join public.push_devices d on d.id=c.device_id join public.notifications n on n.id=c.notification_id;

    -- A few at a time, and last, so this never waits for somebody who is deleting an account.
    delete from public.notifications where id in(
        select old.id from public.notifications old where old.created_at<now()-interval '30 days'
            and old.event_key not like 'wish-removed:%'
        order by old.created_at for update skip locked limit 500
    );
end;
$$;

-- Every picture shown is looked up by its path.
create index profiles_avatar_path_idx on public.profiles(avatar_path) where avatar_path is not null;
create index households_image_path_idx on public.households(image_path) where image_path is not null;

-- All homes share the feed job, so one of them cannot follow without end. An address it already follows
-- is let through, for the table's own key to refuse as followed.
create function loom_private.limit_feed_subscriptions() returns trigger
language plpgsql security definer set search_path = '' as $$
begin
    perform pg_catalog.pg_advisory_xact_lock(pg_catalog.hashtextextended('feeds:' || new.household_id, 0));
    if (select count(*) from public.feed_subscriptions where household_id = new.household_id) >= 50
        and not exists (select 1 from public.feed_subscriptions where household_id = new.household_id and url = new.url) then
        raise exception 'feed.too_many';
    end if;
    return new;
end;
$$;
revoke all on function loom_private.limit_feed_subscriptions() from public, anon, authenticated, service_role;
create trigger feed_limit before insert on public.feed_subscriptions
    for each row execute function loom_private.limit_feed_subscriptions();

-- For the feed job, after it refreshed a feed. Read marks go with their story, so one the feed still
-- lists (p_listed_guids) stays however old it is: it would come back as unread.
create function public.delete_old_articles(p_subscription_id uuid, p_before timestamptz, p_listed_guids text[]) returns integer
language sql set search_path = '' as $$
    with old as (
        delete from public.feed_articles where id in (
            select a.id from public.feed_articles a
            where a.subscription_id = p_subscription_id and a.published_at < p_before
                and a.guid <> all(p_listed_guids)
            order by a.published_at limit 500
        ) returning 1
    )
    select count(*)::integer from old;
$$;
revoke all on function public.delete_old_articles(uuid, timestamptz, text[]) from public, anon, authenticated;
grant execute on function public.delete_old_articles(uuid, timestamptz, text[]) to service_role;

-- The request, the person and the household already tell a repeated deletion apart, so the
-- household's name is not kept once it is gone.
create or replace function loom_private.delete_household(p_household_id uuid, p_name text, p_request_id uuid)
returns void language plpgsql security definer set search_path = '' as $$
declare household public.households; payload jsonb := jsonb_build_object('action','delete');
begin
    if loom_private.management_retry(p_request_id,p_household_id,payload) is not null then return; end if;
    select * into household from public.households where id = p_household_id for update;
    if not found or auth.uid() is null or not loom_private.is_owner(p_household_id) then raise exception 'household.owner_required'; end if;
    if p_name is null or p_name <> household.name then raise exception 'household.name_confirmation'; end if;
    -- Existing receipt-delete triggers enqueue durable object cleanup before the scope disappears.
    delete from public.expense_receipts where household_id = p_household_id;
    delete from public.expense_shares where household_id = p_household_id;
    delete from public.expenses where household_id = p_household_id;
    delete from public.settlements where household_id = p_household_id;
    delete from public.monthly_statements where household_id = p_household_id;
    delete from public.recurring_expenses where household_id = p_household_id;
    delete from public.expense_account_members where household_id = p_household_id;
    delete from public.expense_accounts where household_id = p_household_id;
    delete from public.shopping_items where household_id = p_household_id;
    delete from public.shopping_lists where household_id = p_household_id;
    delete from public.tasks where household_id = p_household_id;
    delete from public.feed_subscriptions where household_id = p_household_id;
    delete from public.notifications where household_id = p_household_id;
    delete from loom_private.statement_runs where household_id = p_household_id;
    delete from loom_private.household_invites where household_id = p_household_id;
    delete from public.household_members where household_id = p_household_id;
    delete from public.households where id = p_household_id;
    perform loom_private.complete_management_operation(p_request_id,p_household_id,payload,'{}'::jsonb);
end;
$$;
update loom_private.management_operations set payload = payload - 'name'
where payload->>'action' = 'delete' and payload ? 'name';

-- Answers whether it applied: a chore somebody moved, or a repeating one they ticked, is left as it is.
-- Apps up to 4.0.34 call complete_task, which goes on answering nothing.
create function loom_private.set_task_completed(p_task_id uuid, p_completed boolean, p_expected_due_at timestamptz)
returns boolean language plpgsql security definer set search_path = '' as $$
declare v_task public.tasks; v_zone text;
begin
    select * into v_task from public.tasks where id = p_task_id for update;
    if auth.uid() is null or not found or not loom_private.is_member(v_task.household_id) then
        raise exception 'Task access denied.';
    end if;
    -- A stale completion cannot advance another occurrence, including a task that gained a date. It did
    -- apply if this person ticked that date before: the answer was lost and they ask again.
    if v_task.due_at is distinct from p_expected_due_at then
        return p_completed and exists (select 1 from public.task_completions done
            where done.task_id = p_task_id and done.user_id = auth.uid()
                and done.due_at is not distinct from p_expected_due_at);
    end if;
    if p_completed and not v_task.completed then
        insert into public.task_completions(task_id, household_id, user_id, assignee_id, due_at)
        values (v_task.id, v_task.household_id, auth.uid(), v_task.assignee_id, v_task.due_at);
    end if;
    if p_completed and not v_task.completed and v_task.recurrence <> 'none' then
        select time_zone into v_zone from public.households where id = v_task.household_id;
        update public.tasks
        set due_at = loom_private.next_task_due(due_at, v_zone, recurrence, repeat_months, repeat_day),
            completed = false,
            assignee_id = case when cardinality(rotation) = 0 then assignee_id
                else coalesce(loom_private.next_in_rotation(household_id, rotation, assignee_id), assignee_id) end
        where id = p_task_id;
    else
        -- Reopening takes back that it was done, so What's new does not go on saying so.
        if v_task.completed and not p_completed then
            delete from public.task_completions where id = (
                select done.id from public.task_completions done where done.task_id = p_task_id
                order by done.completed_at desc limit 1);
        end if;
        update public.tasks set completed = p_completed where id = p_task_id;
    end if;
    return true;
end;
$$;
create function public.set_task_completed(p_task_id uuid, p_completed boolean, p_expected_due_at timestamptz default null)
returns boolean language sql security invoker set search_path = '' as $$
    select loom_private.set_task_completed(p_task_id, p_completed, p_expected_due_at);
$$;
revoke all on function loom_private.set_task_completed(uuid, boolean, timestamptz),
    public.set_task_completed(uuid, boolean, timestamptz) from public, anon;
grant execute on function loom_private.set_task_completed(uuid, boolean, timestamptz),
    public.set_task_completed(uuid, boolean, timestamptz) to authenticated;

create or replace function loom_private.complete_task(p_task_id uuid, p_completed boolean, p_expected_due_at timestamptz)
returns void language plpgsql security definer set search_path = '' as $$
begin
    perform loom_private.set_task_completed(p_task_id, p_completed, p_expected_due_at);
end;
$$;

-- Kept for old apps, now with the checks of the function that replaced it, such as no future dates.
-- A household's everyday account has the household's own id.
create or replace function loom_private.record_settlement(p_id uuid, p_household_id uuid, p_from uuid, p_to uuid, p_amount_minor bigint, p_occurred_on date)
returns uuid language plpgsql security definer set search_path = '' as $$
begin
    return loom_private.record_account_settlement(p_id, p_household_id, p_household_id, p_from, p_to, p_amount_minor, p_occurred_on);
end;
$$;

-- An edit whose answer was lost is sent again. It is already there when the version is the next one
-- and nothing else differs.
create or replace function loom_private.save_expense_account(p_household_id uuid, p_id uuid, p_name text, p_currency text, p_member_ids uuid[], p_archived boolean, p_version bigint)
returns uuid language plpgsql security definer set search_path = '' as $$
declare account public.expense_accounts; v_same_members boolean;
begin
    perform 1 from public.households where id = p_household_id for update;
    if auth.uid() is null or not loom_private.is_member(p_household_id) then
        raise exception 'expenses.account_access_denied';
    end if;
    if p_name is null or length(trim(p_name)) not between 1 and 80 or
       p_currency is null or p_currency not in ('EUR', 'GBP', 'USD', 'CAD', 'AUD') then
        raise exception 'expenses.invalid_account';
    end if;
    perform pg_catalog.pg_advisory_xact_lock(pg_catalog.hashtextextended(p_id::text, 0));
    select * into account from public.expense_accounts where id = p_id for no key update;
    if found then
        if account.household_id <> p_household_id or
           (account.created_by <> auth.uid() and not loom_private.is_owner(p_household_id)) then
            raise exception 'expenses.account_access_denied';
        end if;
        v_same_members := (select array_agg(user_id order by user_id) from public.expense_account_members where account_id = p_id)
            is not distinct from (select array_agg(member order by member) from unnest(p_member_ids) as member);
        if p_version = 0 and account.created_by = auth.uid() and account.name = trim(p_name) and
           account.currency = p_currency and not account.archived and not p_archived and
           v_same_members then return p_id; end if;
        if account.is_default or account.currency <> p_currency then raise exception 'expenses.invalid_account'; end if;
        if account.version = p_version + 1 and account.name = trim(p_name) and account.archived = p_archived and
           v_same_members then return p_id; end if;
        if account.version <> p_version then raise exception 'expenses.record_changed'; end if;
        if not v_same_members then raise exception 'expenses.invalid_account_members'; end if;
        update public.expense_accounts set name = trim(p_name), archived = p_archived, version = version + 1 where id = p_id;
        if p_archived then update public.recurring_expenses set active = false where account_id = p_id and active; end if;
        return p_id;
    end if;
    if p_version <> 0 or p_archived or p_member_ids is null or cardinality(p_member_ids) not between 1 and 100 or
       not (auth.uid() = any(p_member_ids)) or
       (select count(distinct member) from unnest(p_member_ids) as member) <> cardinality(p_member_ids) or
       exists (select 1 from unnest(p_member_ids) as member where not exists (
           select 1 from public.household_members m where m.household_id = p_household_id and m.user_id = member and (m.active or (p_version > 0 and exists(select 1 from public.expense_account_members old_member where old_member.account_id = p_id and old_member.household_id = p_household_id and old_member.user_id = member)))
       )) then raise exception 'expenses.invalid_account_members'; end if;
    insert into public.expense_accounts(id, household_id, name, currency, created_by)
    values (p_id, p_household_id, trim(p_name), p_currency, auth.uid());
    insert into public.expense_account_members(account_id, household_id, user_id)
    select p_id, p_household_id, member from unnest(p_member_ids) as member;
    return p_id;
end;
$$;

-- The name and the icon in one go, so neither is saved without the other. No icon leaves it as it is.
-- An icon has no version of its own, so save_expense_account cannot tell that a repeated save brings
-- another one; that would undo what somebody chose since.
create function loom_private.save_expense_account_with_icon(p_household_id uuid, p_id uuid, p_name text, p_currency text,
    p_member_ids uuid[], p_archived boolean, p_version bigint, p_icon text) returns uuid
language plpgsql security definer set search_path = '' as $$
declare v_stored_version bigint;
begin
    if p_icon is not null and p_icon not in ('home', 'travel', 'event', 'gift', 'food', 'nature', 'pets', 'health') then
        raise exception 'expenses.invalid_account_icon';
    end if;
    perform 1 from public.households where id = p_household_id for update;
    select version into v_stored_version from public.expense_accounts where id = p_id and household_id = p_household_id;
    -- Checks who may change the account, and holds it until this ends.
    perform loom_private.save_expense_account(p_household_id, p_id, p_name, p_currency, p_member_ids, p_archived, p_version);
    if p_icon is not null then
        if v_stored_version <> p_version and exists (
            select 1 from public.expense_accounts where id = p_id and icon is distinct from p_icon) then
            raise exception 'expenses.record_changed';
        end if;
        update public.expense_accounts set icon = p_icon where id = p_id and icon is distinct from p_icon;
    end if;
    return p_id;
end;
$$;
create function public.save_expense_account_with_icon(p_household_id uuid, p_id uuid, p_name text, p_currency text,
    p_member_ids uuid[], p_archived boolean, p_version bigint, p_icon text default null) returns uuid
language sql security invoker set search_path = '' as $$
    select loom_private.save_expense_account_with_icon(p_household_id, p_id, p_name, p_currency, p_member_ids, p_archived, p_version, p_icon);
$$;
revoke all on function loom_private.save_expense_account_with_icon(uuid, uuid, text, text, uuid[], boolean, bigint, text),
    public.save_expense_account_with_icon(uuid, uuid, text, text, uuid[], boolean, bigint, text) from public, anon;
grant execute on function loom_private.save_expense_account_with_icon(uuid, uuid, text, text, uuid[], boolean, bigint, text),
    public.save_expense_account_with_icon(uuid, uuid, text, text, uuid[], boolean, bigint, text) to authenticated, service_role;

-- An edit sent again succeeds here too. Before, only a new expense could be.
create or replace function loom_private.save_account_expense(p_id uuid, p_household_id uuid, p_account_id uuid, p_title text, p_amount_minor bigint, p_paid_by uuid, p_category text, p_occurred_on date, p_recurring boolean, p_shares jsonb, p_version bigint, p_split_method text, p_split_values jsonb, p_original_currency text default null, p_original_amount_minor bigint default null, p_exchange_rate numeric default null)
returns uuid language plpgsql security definer set search_path = '' as $$
declare existing public.expenses; rule_id uuid; v_sent_again boolean;
begin
    perform 1 from public.households where id = p_household_id for update;
    if auth.uid() is null or not loom_private.is_member(p_household_id) then
        raise exception 'expenses.account_access_denied';
    end if;
    perform 1 from public.expense_accounts where id = p_account_id and household_id = p_household_id for no key update;
    perform loom_private.validate_retained_account_expense(p_household_id, p_account_id, p_title, p_amount_minor, p_paid_by, p_occurred_on, p_shares, case when p_version > 0 then p_id else null end);
    if p_version is null or p_version < 0 or p_split_method is null or
       p_split_method not in ('equal', 'shares', 'amounts', 'percentages') or
       p_split_values is null or jsonb_typeof(p_split_values) <> 'object' then raise exception 'expenses.invalid_split'; end if;
    perform loom_private.validate_expense_split(p_amount_minor, p_shares, p_split_method, p_split_values);
    -- An expense paid in another currency keeps what was paid and the rate used; everything that
    -- moves balances stays in the account's currency.
    perform loom_private.validate_original_amount(p_account_id, p_amount_minor, p_original_currency,
        p_original_amount_minor, p_exchange_rate, p_recurring);
    perform pg_catalog.pg_advisory_xact_lock(pg_catalog.hashtextextended(p_id::text, 0));
    select * into existing from public.expenses where id = p_id for update;
    if found then
        if existing.household_id <> p_household_id or existing.account_id <> p_account_id or existing.voided_at is not null then
            raise exception 'expenses.record_changed';
        end if;
        v_sent_again := (p_version = 0 and existing.created_by = auth.uid())
            or (p_version > 0 and existing.version = p_version + 1);
        -- A new expense sent again may bring a newer rate that comes to the same amount: it is still the
        -- one that is there. In an edit the rate may be all that was changed.
        if v_sent_again and existing.title = trim(p_title) and
           existing.amount_minor = p_amount_minor and existing.paid_by = p_paid_by and existing.category = p_category and
           existing.occurred_on = p_occurred_on and (existing.recurring_rule_id is not null) = p_recurring and
           existing.split_method = p_split_method and existing.split_values = p_split_values and
           existing.original_currency is not distinct from p_original_currency and
           existing.original_amount_minor is not distinct from p_original_amount_minor and
           (p_version = 0 or existing.exchange_rate is not distinct from p_exchange_rate) and
           (select jsonb_object_agg(user_id::text, amount_minor) from public.expense_shares where expense_id = p_id) = p_shares then
            return p_id;
        end if;
        if auth.uid() not in (existing.created_by, existing.paid_by) and not loom_private.is_owner(p_household_id) then
            raise exception 'expenses.account_access_denied';
        end if;
        if existing.version <> p_version or (existing.recurring_rule_id is not null) <> p_recurring then
            raise exception 'expenses.record_changed';
        end if;
        update public.expenses set title = trim(p_title), amount_minor = p_amount_minor, paid_by = p_paid_by,
            category = p_category, occurred_on = p_occurred_on, split_method = p_split_method,
            split_values = p_split_values, original_currency = p_original_currency,
            original_amount_minor = p_original_amount_minor, exchange_rate = p_exchange_rate,
            version = version + 1 where id = p_id;
        delete from public.expense_shares where expense_id = p_id;
    else
        if p_version <> 0 then raise exception 'expenses.record_changed'; end if;
        if p_recurring then
            insert into public.recurring_expenses(household_id, account_id, title, amount_minor, paid_by, category,
                shares, anchor_day, next_on, created_by, split_method, split_values)
            values (p_household_id, p_account_id, trim(p_title), p_amount_minor, p_paid_by, p_category, p_shares,
                extract(day from p_occurred_on)::integer,
                loom_private.next_month_date(p_occurred_on, extract(day from p_occurred_on)::integer), auth.uid(), p_split_method, p_split_values)
            returning id into rule_id;
        end if;
        insert into public.expenses(id, household_id, account_id, title, amount_minor, paid_by, category,
            occurred_on, recurring_rule_id, created_by, split_method, split_values,
            original_currency, original_amount_minor, exchange_rate)
        values (p_id, p_household_id, p_account_id, trim(p_title), p_amount_minor, p_paid_by, p_category,
            p_occurred_on, rule_id, auth.uid(), p_split_method, p_split_values,
            p_original_currency, p_original_amount_minor, p_exchange_rate);
        insert into public.notifications(household_id, user_id, event_key, title, body, data)
        select p_household_id, m.user_id, 'expense:' || p_id, 'A new shared expense',
            'There’s a new expense in your household.',
            jsonb_build_object('route', 'money', 'household_id', p_household_id, 'account_id', p_account_id)
        from public.expense_account_members m join public.household_members hm
            on hm.household_id = m.household_id and hm.user_id = m.user_id
        where m.account_id = p_account_id and hm.active and m.user_id <> auth.uid()
        on conflict(user_id, event_key) do nothing;
    end if;
    insert into public.expense_shares(expense_id, household_id, user_id, amount_minor)
    select p_id, p_household_id, key::uuid, value::text::bigint from jsonb_each(p_shares);
    return p_id;
end;
$$;

-- An edit sent again succeeds, and a new goal sent again no longer counts itself among the fifty.
create or replace function loom_private.save_savings_goal(p_household_id uuid, p_id uuid, p_version bigint, p_name text, p_icon text, p_target_minor bigint, p_target_month date, p_remind_monthly boolean)
returns void language plpgsql security definer set search_path = '' as $$
begin
    if auth.uid() is null or not loom_private.is_member(p_household_id) then
        raise exception 'savings.access_denied';
    end if;
    if p_version = 0 then
        -- This goal may be there already, when its answer was lost.
        if (select count(*) from public.savings_goals
            where household_id = p_household_id and id <> p_id) >= 50 then
            raise exception 'savings.too_many';
        end if;
        insert into public.savings_goals(id, household_id, name, icon, target_minor, target_month,
            remind_monthly, created_by)
        values (p_id, p_household_id, trim(p_name), p_icon, p_target_minor, p_target_month,
            p_remind_monthly, auth.uid())
        -- Asking again after a lost reply is the same goal.
        on conflict (id) do update set name = excluded.name, icon = excluded.icon,
            target_minor = excluded.target_minor, target_month = excluded.target_month,
            remind_monthly = excluded.remind_monthly
        where savings_goals.household_id = p_household_id
            and savings_goals.created_by = auth.uid() and savings_goals.version = 1;
        if not found then raise exception 'savings.changed'; end if;
        return;
    end if;
    update public.savings_goals set name = trim(p_name), icon = p_icon,
        target_minor = p_target_minor, target_month = p_target_month,
        remind_monthly = p_remind_monthly, version = version + 1
    where id = p_id and household_id = p_household_id and version = p_version;
    if not found and not exists (select 1 from public.savings_goals
        where id = p_id and household_id = p_household_id and version = p_version + 1
            and name = trim(p_name) and icon = p_icon and target_minor is not distinct from p_target_minor
            and target_month is not distinct from p_target_month and remind_monthly = p_remind_monthly) then
        raise exception 'savings.changed';
    end if;
end;
$$;

-- Deleting a goal again, or one somebody else just deleted, succeeds. Before, it said the goal had changed.
create or replace function loom_private.delete_savings_goal(p_household_id uuid, p_id uuid, p_version bigint)
returns void language plpgsql security definer set search_path = '' as $$
begin
    if auth.uid() is null or not loom_private.is_member(p_household_id) then
        raise exception 'savings.access_denied';
    end if;
    delete from public.savings_goals
    where id = p_id and household_id = p_household_id and version = p_version;
    -- One that is already gone is what was asked for.
    if not found and exists (select 1 from public.savings_goals
        where id = p_id and household_id = p_household_id) then
        raise exception 'savings.changed';
    end if;
end;
$$;

create or replace function loom_private.delete_savings_entry(p_household_id uuid, p_id uuid)
returns void language plpgsql security definer set search_path = '' as $$
declare entry record;
begin
    if auth.uid() is null or not loom_private.is_member(p_household_id) then
        raise exception 'savings.access_denied';
    end if;
    -- The amount is read once the goal is held, or it could be corrected in between.
    perform 1 from public.savings_goals where id = (select goal_id from public.savings_entries
        where id = p_id and household_id = p_household_id) for update;
    select goal_id, amount_minor into entry from public.savings_entries
    where id = p_id and household_id = p_household_id;
    if not found then return; end if;
    if (select sum(amount_minor) from public.savings_entries where goal_id = entry.goal_id)
        - entry.amount_minor < 0 then
        raise exception 'savings.not_enough';
    end if;
    delete from public.savings_entries where id = p_id;
end;
$$;

commit;
