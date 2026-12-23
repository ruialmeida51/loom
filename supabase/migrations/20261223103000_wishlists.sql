begin;

-- A wishlist keeps a secret from the person who wrote it. Nobody can read these tables directly:
-- household_wishlists() is the only way in, and it tells owners nothing about who took what, or
-- that anything was taken. Nothing an owner can call may answer differently because of a claim.
create table public.wishes (
    id uuid primary key,
    household_id uuid not null references public.households(id) on delete cascade,
    owner_id uuid not null references public.profiles(id),
    title text not null check (length(trim(title)) between 1 and 80),
    detail text not null default '' check (length(detail) <= 300),
    link text not null default '' check (link = '' or (length(link) <= 2000 and link ~* '^https?://')),
    price_minor bigint check (price_minor between 1 and 100000000000),
    created_at timestamptz not null default now(),
    received_at timestamptz,
    removed_at timestamptz,
    revealed_at timestamptz,
    version bigint not null default 1
);
create index wishes_household_idx on public.wishes(household_id, owner_id, created_at);
create index wishes_owner_idx on public.wishes(owner_id);
-- No amount is "I'll get it", one person for the whole present. An amount is a part of it.
create table public.wish_claims (
    id uuid primary key default gen_random_uuid(),
    wish_id uuid not null references public.wishes(id) on delete cascade,
    user_id uuid not null references public.profiles(id),
    amount_minor bigint check (amount_minor between 1 and 100000000000),
    buyer boolean not null default false,
    paid_back boolean not null default false,
    created_at timestamptz not null default now(),
    unique (wish_id, user_id)
);
create index wish_claims_user_idx on public.wish_claims(user_id);
-- Things someone said they would like. Private to the author until they show it to the others.
create table public.gift_ideas (
    id uuid primary key,
    household_id uuid not null references public.households(id) on delete cascade,
    author_id uuid not null references public.profiles(id),
    for_user_id uuid not null references public.profiles(id),
    title text not null check (length(trim(title)) between 1 and 80),
    detail text not null default '' check (length(detail) <= 300),
    shared boolean not null default false,
    given_on date,
    created_at timestamptz not null default now(),
    version bigint not null default 1,
    check (author_id <> for_user_id)
);
create index gift_ideas_household_idx on public.gift_ideas(household_id, created_at);
create index gift_ideas_author_idx on public.gift_ideas(author_id);
create index gift_ideas_recipient_idx on public.gift_ideas(for_user_id);
-- A birthday is a day and a month. Loom never asks for the year.
create table public.wishlist_profiles (
    household_id uuid not null references public.households(id) on delete cascade,
    user_id uuid not null references public.profiles(id),
    birthday_month smallint check (birthday_month between 1 and 12),
    birthday_day smallint check (birthday_day between 1 and 31),
    reminder text not null default 'both' check (reminder in ('both', 'two_weeks', 'three_days', 'off')),
    hidden_from uuid[] not null default '{}',
    primary key (household_id, user_id),
    check ((birthday_month is null) = (birthday_day is null))
);
create index wishlist_profiles_user_idx on public.wishlist_profiles(user_id);
alter table public.wishes enable row level security;
revoke all on public.wishes from public, anon, authenticated;
grant all on public.wishes to service_role;
alter table public.wish_claims enable row level security;
revoke all on public.wish_claims from public, anon, authenticated;
grant all on public.wish_claims to service_role;
alter table public.gift_ideas enable row level security;
revoke all on public.gift_ideas from public, anon, authenticated;
grant all on public.gift_ideas to service_role;
alter table public.wishlist_profiles enable row level security;
revoke all on public.wishlist_profiles from public, anon, authenticated;
grant all on public.wishlist_profiles to service_role;

create function loom_private.can_see_wishlist(p_household_id uuid, p_owner_id uuid) returns boolean
language sql stable security definer set search_path = '' as $$
    select not exists (select 1 from public.wishlist_profiles
        where household_id = p_household_id and user_id = p_owner_id
            and auth.uid() = any(hidden_from));
$$;
-- 29 February is kept on 28 February in the years without one.
create function loom_private.birthday_in(p_year integer, p_month integer, p_day integer) returns date
language sql immutable set search_path = '' as $$
    select least(make_date(p_year, p_month, 1) + (p_day - 1),
        (make_date(p_year, p_month, 1) + interval '1 month')::date - 1);
$$;
revoke all on function loom_private.can_see_wishlist(uuid, uuid),
    loom_private.birthday_in(integer, integer, integer) from public, anon, authenticated;

-- The secret can come out once the birthday after the last promise has passed, or once the owner
-- says they have it.
create function loom_private.can_reveal_wish(p_wish public.wishes) returns boolean
language sql stable security definer set search_path = '' as $$
    select p_wish.received_at is not null or exists (
        select 1 from public.wishlist_profiles p
        join public.households h on h.id = p.household_id
        cross join generate_series(0, 1) as ago
        cross join lateral (select loom_private.birthday_in(
            extract(year from now() at time zone h.time_zone)::integer - ago,
            p.birthday_month, p.birthday_day) as day) as b
        where p.household_id = p_wish.household_id and p.user_id = p_wish.owner_id
            and p.birthday_month is not null and b.day < (now() at time zone h.time_zone)::date
            and b.day >= (select max(c.created_at at time zone h.time_zone)::date
                from public.wish_claims c where c.wish_id = p_wish.id));
$$;
create function loom_private.wish_claims_json(p_wish public.wishes) returns jsonb
language sql stable security definer set search_path = '' as $$
    select coalesce(jsonb_agg(jsonb_build_object('user_id', c.user_id, 'amount_minor', c.amount_minor,
        'buyer', c.buyer, 'paid_back', c.paid_back) order by c.created_at), '[]')
    from public.wish_claims c join public.household_members m
        on m.household_id = p_wish.household_id and m.user_id = c.user_id and m.active
    where c.wish_id = p_wish.id;
$$;
-- Takes someone's promises back: on one wish, on everything one person still wants, or all of them.
create function loom_private.drop_wish_claims(
    p_household_id uuid,
    p_user_id uuid,
    p_wish_id uuid,
    p_owner_id uuid
) returns void
language plpgsql security definer set search_path = '' as $$
declare dropped record;
begin
    for dropped in
        delete from public.wish_claims c using public.wishes w
        where w.id = c.wish_id and w.household_id = p_household_id and c.user_id = p_user_id
            and (p_wish_id is null or w.id = p_wish_id)
            and (p_owner_id is null or (w.owner_id = p_owner_id and w.received_at is null))
        returning c.wish_id, c.buyer
    loop
        -- What was paid back went to the buyer who is gone.
        if dropped.buyer then
            update public.wish_claims set paid_back = false where wish_id = dropped.wish_id;
        end if;
        -- With nobody left to thank, the next promise has to be a secret again.
        update public.wishes set revealed_at = null
        where id = dropped.wish_id and revealed_at is not null
            and not exists (select 1 from public.wish_claims where wish_id = dropped.wish_id);
    end loop;
end;
$$;
-- Whoever can no longer open a list hears that what they were getting is gone, exactly as if it had
-- been removed, and it is free again. The owner is told nothing. A present already given stays given.
create function loom_private.let_go_of_hidden_wishes(p_household_id uuid, p_owner_id uuid) returns void
language plpgsql security definer set search_path = '' as $$
declare hidden uuid[];
begin
    select hidden_from into hidden from public.wishlist_profiles
    where household_id = p_household_id and user_id = p_owner_id;
    insert into public.notifications(household_id, user_id, event_key, title, body, data)
    select p_household_id, c.user_id, 'wish-removed:' || c.id, 'A wish was removed',
        'Something you were getting is no longer on a wishlist.',
        jsonb_build_object('route', 'wishlists', 'household_id', p_household_id)
    from public.wish_claims c join public.wishes w on w.id = c.wish_id
    where w.household_id = p_household_id and w.owner_id = p_owner_id
        and w.received_at is null and c.user_id = any(hidden)
    on conflict (user_id, event_key) do nothing;
    perform loom_private.drop_wish_claims(p_household_id, person.id, null, p_owner_id)
    from unnest(hidden) as person(id);
end;
$$;
-- Someone who leaves would otherwise keep a present that nobody else could see or take.
create function loom_private.release_promises_on_leaving() returns trigger
language plpgsql security definer set search_path = '' as $$
begin
    perform loom_private.drop_wish_claims(new.household_id, new.user_id, null, null);
    return new;
end;
$$;
create trigger household_members_release_promises after update of active on public.household_members
    for each row when (old.active and not new.active)
    execute function loom_private.release_promises_on_leaving();
revoke all on function loom_private.can_reveal_wish(public.wishes),
    loom_private.drop_wish_claims(uuid, uuid, uuid, uuid), loom_private.let_go_of_hidden_wishes(uuid, uuid),
    loom_private.release_promises_on_leaving(),
    loom_private.wish_claims_json(public.wishes) from public, anon, authenticated;

create function loom_private.household_wishlists(p_household_id uuid) returns jsonb
language plpgsql stable security definer set search_path = '' as $$
begin
    if auth.uid() is null or not loom_private.is_member(p_household_id) then
        raise exception 'wishlists.access_denied';
    end if;
    return jsonb_build_object(
        'profiles', coalesce((select jsonb_agg(jsonb_build_object(
                'user_id', p.user_id, 'birthday_month', p.birthday_month,
                'birthday_day', p.birthday_day,
                'visible', p.user_id = auth.uid() or not (auth.uid() = any(p.hidden_from)),
                -- Someone's own choices are nobody else's business.
                'reminder', case when p.user_id = auth.uid() then p.reminder end,
                'hidden_from', case when p.user_id = auth.uid() then to_jsonb(p.hidden_from) end))
            from public.wishlist_profiles p
            join public.household_members m on m.household_id = p.household_id
                and m.user_id = p.user_id and m.active
            where p.household_id = p_household_id), '[]'),
        'wishes', coalesce((select jsonb_agg(jsonb_build_object(
                'id', w.id, 'owner_id', w.owner_id, 'title', w.title, 'detail', w.detail,
                'link', w.link, 'price_minor', w.price_minor, 'created_at', w.created_at,
                'received', w.received_at is not null, 'version', w.version,
                'removed', w.removed_at is not null, 'revealed', w.revealed_at is not null,
                'can_reveal', case when w.owner_id <> auth.uid()
                    then loom_private.can_reveal_wish(w) end,
                'claims', case when w.owner_id <> auth.uid() or w.revealed_at is not null
                    then loom_private.wish_claims_json(w) end) order by w.created_at)
            from public.wishes w
            join public.household_members m on m.household_id = w.household_id
                and m.user_id = w.owner_id and m.active
            where w.household_id = p_household_id
                and (w.owner_id = auth.uid()
                    or loom_private.can_see_wishlist(p_household_id, w.owner_id))
                -- A removed wish stays only for whoever had taken it.
                and (w.removed_at is null or (w.owner_id <> auth.uid() and exists (
                    select 1 from public.wish_claims c
                    where c.wish_id = w.id and c.user_id = auth.uid())))), '[]'),
        'ideas', coalesce((select jsonb_agg(jsonb_build_object(
                'id', i.id, 'author_id', i.author_id, 'for_user_id', i.for_user_id,
                'title', i.title, 'detail', i.detail, 'shared', i.shared,
                'given_on', i.given_on, 'version', i.version) order by i.created_at)
            from public.gift_ideas i
            join public.household_members m on m.household_id = i.household_id
                and m.user_id = i.for_user_id and m.active
            where i.household_id = p_household_id and i.for_user_id <> auth.uid()
                and (i.author_id = auth.uid() or i.shared)), '[]'));
end;
$$;
create function public.household_wishlists(p_household_id uuid) returns jsonb
language sql stable security invoker set search_path = '' as $$
    select loom_private.household_wishlists(p_household_id);
$$;

create function loom_private.save_wish(
    p_household_id uuid,
    p_id uuid,
    p_version bigint,
    p_title text,
    p_detail text,
    p_link text,
    p_price_minor bigint
) returns void
language plpgsql security definer set search_path = '' as $$
begin
    if auth.uid() is null or not loom_private.is_member(p_household_id) then
        raise exception 'wishlists.access_denied';
    end if;
    if p_version = 0 then
        if (select count(*) from public.wishes where household_id = p_household_id
            and owner_id = auth.uid() and removed_at is null) >= 200 then
            raise exception 'wishlists.too_many';
        end if;
        insert into public.wishes(id, household_id, owner_id, title, detail, link, price_minor)
        values (p_id, p_household_id, auth.uid(), trim(p_title), trim(p_detail), trim(p_link),
            p_price_minor)
        -- Asking again after a lost reply is the same wish.
        on conflict (id) do update set title = excluded.title, detail = excluded.detail,
            link = excluded.link, price_minor = excluded.price_minor
        where wishes.household_id = p_household_id and wishes.owner_id = auth.uid()
            and wishes.version = 1 and wishes.removed_at is null;
        if not found then raise exception 'wishlists.changed'; end if;
        return;
    end if;
    update public.wishes set title = trim(p_title), detail = trim(p_detail), link = trim(p_link),
        price_minor = p_price_minor, version = version + 1
    where id = p_id and household_id = p_household_id and owner_id = auth.uid()
        and version = p_version and removed_at is null;
    if not found then raise exception 'wishlists.changed'; end if;
end;
$$;
create function public.save_wish(
    p_household_id uuid,
    p_id uuid,
    p_version bigint,
    p_title text,
    p_detail text,
    p_link text,
    p_price_minor bigint
) returns void
language sql security invoker set search_path = '' as $$
    select loom_private.save_wish(p_household_id, p_id, p_version, p_title, p_detail, p_link, p_price_minor);
$$;

create function loom_private.receive_wish(p_household_id uuid, p_id uuid, p_received boolean) returns void
language plpgsql security definer set search_path = '' as $$
begin
    if auth.uid() is null or not loom_private.is_member(p_household_id) then
        raise exception 'wishlists.access_denied';
    end if;
    -- A wish still to be granted is a secret again, whatever was shown while it was not.
    update public.wishes set received_at = case when p_received then now() end,
        revealed_at = case when p_received then revealed_at end
    where id = p_id and household_id = p_household_id and owner_id = auth.uid()
        and removed_at is null;
    if not found then raise exception 'wishlists.not_found'; end if;
    -- Someone the list was hidden from meanwhile could neither see this wish nor let go of it.
    if not p_received then
        perform loom_private.let_go_of_hidden_wishes(p_household_id, auth.uid());
    end if;
end;
$$;
create function public.receive_wish(p_household_id uuid, p_id uuid, p_received boolean) returns void
language sql security invoker set search_path = '' as $$
    select loom_private.receive_wish(p_household_id, p_id, p_received);
$$;

create function loom_private.delete_wish(p_household_id uuid, p_id uuid) returns void
language plpgsql security definer set search_path = '' as $$
begin
    if auth.uid() is null or not loom_private.is_member(p_household_id) then
        raise exception 'wishlists.access_denied';
    end if;
    if not exists (select 1 from public.wishes where id = p_id
        and household_id = p_household_id and owner_id = auth.uid()) then
        raise exception 'wishlists.not_found';
    end if;
    update public.wishes set removed_at = coalesce(removed_at, now()) where id = p_id;
    -- Only the people who had taken it hear about it. Its owner gets the same answer either way.
    insert into public.notifications(household_id, user_id, event_key, title, body, data)
    select p_household_id, c.user_id, 'wish-removed:' || c.id, 'A wish was removed',
        'Something you were getting is no longer on a wishlist.',
        jsonb_build_object('route', 'wishlists', 'household_id', p_household_id)
    from public.wish_claims c join public.household_members m
        on m.household_id = p_household_id and m.user_id = c.user_id and m.active
    where c.wish_id = p_id
    on conflict (user_id, event_key) do nothing;
end;
$$;
create function public.delete_wish(p_household_id uuid, p_id uuid) returns void
language sql security invoker set search_path = '' as $$
    select loom_private.delete_wish(p_household_id, p_id);
$$;

create function loom_private.claim_wish(p_household_id uuid, p_id uuid, p_amount_minor bigint) returns void
language plpgsql security definer set search_path = '' as $$
declare wish public.wishes;
begin
    if auth.uid() is null or not loom_private.is_member(p_household_id) then
        raise exception 'wishlists.access_denied';
    end if;
    -- A wish whose owner is not this caller and has not hidden their list from them.
    select w.* into wish from public.wishes w
    where w.id = p_id and w.household_id = p_household_id for update;
    if not found or wish.owner_id = auth.uid()
        or not loom_private.can_see_wishlist(p_household_id, wish.owner_id) then
        raise exception 'wishlists.not_found';
    end if;
    if wish.removed_at is not null or wish.received_at is not null then
        raise exception 'wishlists.not_found';
    end if;
    -- Its owner reads the promises by now, so a new one would not be a surprise.
    if wish.revealed_at is not null then raise exception 'wishlists.revealed'; end if;
    if p_amount_minor is null then
        if exists (select 1 from public.wish_claims where wish_id = p_id and user_id <> auth.uid()) then
            raise exception 'wishlists.taken';
        end if;
    else
        if wish.price_minor is null then raise exception 'wishlists.no_price'; end if;
        if exists (select 1 from public.wish_claims
            where wish_id = p_id and user_id <> auth.uid() and amount_minor is null) then
            raise exception 'wishlists.taken';
        end if;
        if p_amount_minor + coalesce((select sum(amount_minor) from public.wish_claims
            where wish_id = p_id and user_id <> auth.uid()), 0) > wish.price_minor then
            raise exception 'wishlists.too_much';
        end if;
    end if;
    insert into public.wish_claims(wish_id, user_id, amount_minor)
    values (p_id, auth.uid(), p_amount_minor)
    on conflict (wish_id, user_id) do update set amount_minor = excluded.amount_minor;
end;
$$;
create function public.claim_wish(p_household_id uuid, p_id uuid, p_amount_minor bigint) returns void
language sql security invoker set search_path = '' as $$
    select loom_private.claim_wish(p_household_id, p_id, p_amount_minor);
$$;

create function loom_private.release_wish(p_household_id uuid, p_id uuid) returns void
language plpgsql security definer set search_path = '' as $$
begin
    if auth.uid() is null or not loom_private.is_member(p_household_id) then
        raise exception 'wishlists.access_denied';
    end if;
    perform 1 from public.wishes where id = p_id and household_id = p_household_id for update;
    perform loom_private.drop_wish_claims(p_household_id, auth.uid(), p_id, null);
end;
$$;
create function public.release_wish(p_household_id uuid, p_id uuid) returns void
language sql security invoker set search_path = '' as $$
    select loom_private.release_wish(p_household_id, p_id);
$$;

create function loom_private.set_wish_buyer(p_household_id uuid, p_id uuid, p_user_id uuid) returns void
language plpgsql security definer set search_path = '' as $$
declare wish public.wishes;
begin
    if auth.uid() is null or not loom_private.is_member(p_household_id) then
        raise exception 'wishlists.access_denied';
    end if;
    -- A wish whose owner is not this caller and has not hidden their list from them.
    select w.* into wish from public.wishes w
    where w.id = p_id and w.household_id = p_household_id for update;
    if not found or wish.owner_id = auth.uid()
        or not loom_private.can_see_wishlist(p_household_id, wish.owner_id) then
        raise exception 'wishlists.not_found';
    end if;
    -- Only the people chipping in decide which of them buys it.
    if not exists (select 1 from public.wish_claims where wish_id = p_id and user_id = auth.uid())
        or not exists (select 1 from public.wish_claims where wish_id = p_id and user_id = p_user_id) then
        raise exception 'wishlists.not_found';
    end if;
    -- What was paid back went to the previous buyer, so a new one starts from nothing.
    if exists (select 1 from public.wish_claims
        where wish_id = p_id and user_id = p_user_id and buyer) then return; end if;
    update public.wish_claims set buyer = (user_id = p_user_id), paid_back = false
    where wish_id = p_id;
end;
$$;
create function public.set_wish_buyer(p_household_id uuid, p_id uuid, p_user_id uuid) returns void
language sql security invoker set search_path = '' as $$
    select loom_private.set_wish_buyer(p_household_id, p_id, p_user_id);
$$;

create function loom_private.set_wish_paid_back(p_household_id uuid, p_id uuid, p_paid boolean) returns void
language plpgsql security definer set search_path = '' as $$
declare wish public.wishes;
begin
    if auth.uid() is null or not loom_private.is_member(p_household_id) then
        raise exception 'wishlists.access_denied';
    end if;
    -- A wish whose owner is not this caller and has not hidden their list from them.
    select w.* into wish from public.wishes w
    where w.id = p_id and w.household_id = p_household_id for update;
    if not found or wish.owner_id = auth.uid()
        or not loom_private.can_see_wishlist(p_household_id, wish.owner_id) then
        raise exception 'wishlists.not_found';
    end if;
    update public.wish_claims set paid_back = p_paid
    where wish_id = p_id and user_id = auth.uid() and not buyer;
    if not found then raise exception 'wishlists.not_found'; end if;
end;
$$;
create function public.set_wish_paid_back(p_household_id uuid, p_id uuid, p_paid boolean) returns void
language sql security invoker set search_path = '' as $$
    select loom_private.set_wish_paid_back(p_household_id, p_id, p_paid);
$$;

create function loom_private.remind_wish_givers(p_household_id uuid, p_id uuid) returns void
language plpgsql security definer set search_path = '' as $$
declare wish public.wishes;
begin
    if auth.uid() is null or not loom_private.is_member(p_household_id) then
        raise exception 'wishlists.access_denied';
    end if;
    -- A wish whose owner is not this caller and has not hidden their list from them.
    select w.* into wish from public.wishes w
    where w.id = p_id and w.household_id = p_household_id for update;
    if not found or wish.owner_id = auth.uid()
        or not loom_private.can_see_wishlist(p_household_id, wish.owner_id) then
        raise exception 'wishlists.not_found';
    end if;
    if not exists (select 1 from public.wish_claims where wish_id = p_id and user_id = auth.uid()) then
        raise exception 'wishlists.not_found';
    end if;
    -- Once a day at most, and never to the person it is for.
    insert into public.notifications(household_id, user_id, event_key, title, body, data)
    select p_household_id, c.user_id, 'wish-nudge:' || p_id || ':' || current_date,
        'About a present', 'Someone you are chipping in with sent a reminder.',
        jsonb_build_object('route', 'wishlists', 'household_id', p_household_id)
    from public.wish_claims c join public.household_members m
        on m.household_id = p_household_id and m.user_id = c.user_id and m.active
    where c.wish_id = p_id and c.user_id <> auth.uid() and c.user_id <> wish.owner_id
    on conflict (user_id, event_key) do nothing;
end;
$$;
create function public.remind_wish_givers(p_household_id uuid, p_id uuid) returns void
language sql security invoker set search_path = '' as $$
    select loom_private.remind_wish_givers(p_household_id, p_id);
$$;

create function loom_private.reveal_wish(p_household_id uuid, p_id uuid) returns void
language plpgsql security definer set search_path = '' as $$
declare wish public.wishes;
begin
    if auth.uid() is null or not loom_private.is_member(p_household_id) then
        raise exception 'wishlists.access_denied';
    end if;
    -- A wish whose owner is not this caller and has not hidden their list from them.
    select w.* into wish from public.wishes w
    where w.id = p_id and w.household_id = p_household_id for update;
    if not found or wish.owner_id = auth.uid()
        or not loom_private.can_see_wishlist(p_household_id, wish.owner_id) then
        raise exception 'wishlists.not_found';
    end if;
    if not exists (select 1 from public.wish_claims where wish_id = p_id and user_id = auth.uid()) then
        raise exception 'wishlists.not_found';
    end if;
    if not loom_private.can_reveal_wish(wish) then raise exception 'wishlists.too_early'; end if;
    update public.wishes set revealed_at = now() where id = p_id;
end;
$$;
create function public.reveal_wish(p_household_id uuid, p_id uuid) returns void
language sql security invoker set search_path = '' as $$
    select loom_private.reveal_wish(p_household_id, p_id);
$$;

create function loom_private.save_gift_idea(
    p_household_id uuid,
    p_id uuid,
    p_version bigint,
    p_for_user_id uuid,
    p_title text,
    p_detail text,
    p_shared boolean,
    p_given_on date
) returns void
language plpgsql security definer set search_path = '' as $$
begin
    if auth.uid() is null or not loom_private.is_member(p_household_id) then
        raise exception 'wishlists.access_denied';
    end if;
    if p_for_user_id = auth.uid() or not exists (select 1 from public.household_members
        where household_id = p_household_id and user_id = p_for_user_id and active) then
        raise exception 'wishlists.not_found';
    end if;
    if p_version = 0 then
        if (select count(*) from public.gift_ideas where household_id = p_household_id
            and author_id = auth.uid()) >= 500 then
            raise exception 'wishlists.too_many';
        end if;
        insert into public.gift_ideas(id, household_id, author_id, for_user_id, title, detail,
            shared, given_on)
        values (p_id, p_household_id, auth.uid(), p_for_user_id, trim(p_title), trim(p_detail),
            p_shared, p_given_on)
        on conflict (id) do update set for_user_id = excluded.for_user_id, title = excluded.title,
            detail = excluded.detail, shared = excluded.shared, given_on = excluded.given_on
        where gift_ideas.household_id = p_household_id and gift_ideas.author_id = auth.uid()
            and gift_ideas.version = 1;
        if not found then raise exception 'wishlists.changed'; end if;
        return;
    end if;
    update public.gift_ideas set title = trim(p_title), detail = trim(p_detail),
        shared = p_shared, given_on = p_given_on, version = version + 1
    where id = p_id and household_id = p_household_id and author_id = auth.uid()
        and version = p_version;
    if not found then raise exception 'wishlists.changed'; end if;
end;
$$;
create function public.save_gift_idea(
    p_household_id uuid,
    p_id uuid,
    p_version bigint,
    p_for_user_id uuid,
    p_title text,
    p_detail text,
    p_shared boolean,
    p_given_on date
) returns void
language sql security invoker set search_path = '' as $$
    select loom_private.save_gift_idea(p_household_id, p_id, p_version, p_for_user_id, p_title, p_detail, p_shared, p_given_on);
$$;

create function loom_private.delete_gift_idea(p_household_id uuid, p_id uuid) returns void
language plpgsql security definer set search_path = '' as $$
begin
    if auth.uid() is null or not loom_private.is_member(p_household_id) then
        raise exception 'wishlists.access_denied';
    end if;
    delete from public.gift_ideas
    where id = p_id and household_id = p_household_id and author_id = auth.uid();
end;
$$;
create function public.delete_gift_idea(p_household_id uuid, p_id uuid) returns void
language sql security invoker set search_path = '' as $$
    select loom_private.delete_gift_idea(p_household_id, p_id);
$$;

create function loom_private.save_wishlist_profile(
    p_household_id uuid,
    p_birthday_month integer,
    p_birthday_day integer,
    p_reminder text,
    p_hidden_from uuid[]
) returns void
language plpgsql security definer set search_path = '' as $$
begin
    if auth.uid() is null or not loom_private.is_member(p_household_id) then
        raise exception 'wishlists.access_denied';
    end if;
    -- 2024 is a leap year, so 29 February is a real birthday.
    if p_birthday_month is not null and p_birthday_day > extract(day from
        (make_date(2024, p_birthday_month, 1) + interval '1 month - 1 day')) then
        raise exception 'wishlists.invalid_birthday';
    end if;
    insert into public.wishlist_profiles(household_id, user_id, birthday_month, birthday_day,
        reminder, hidden_from)
    values (p_household_id, auth.uid(), p_birthday_month, p_birthday_day, p_reminder, p_hidden_from)
    on conflict (household_id, user_id) do update set birthday_month = excluded.birthday_month,
        birthday_day = excluded.birthday_day, reminder = excluded.reminder,
        hidden_from = excluded.hidden_from;
    perform loom_private.let_go_of_hidden_wishes(p_household_id, auth.uid());
end;
$$;
create function public.save_wishlist_profile(
    p_household_id uuid,
    p_birthday_month integer,
    p_birthday_day integer,
    p_reminder text,
    p_hidden_from uuid[]
) returns void
language sql security invoker set search_path = '' as $$
    select loom_private.save_wishlist_profile(p_household_id, p_birthday_month, p_birthday_day, p_reminder, p_hidden_from);
$$;

revoke all on function loom_private.household_wishlists(uuid), public.household_wishlists(uuid),
    loom_private.save_wish(uuid, uuid, bigint, text, text, text, bigint), public.save_wish(uuid, uuid, bigint, text, text, text, bigint),
    loom_private.receive_wish(uuid, uuid, boolean), public.receive_wish(uuid, uuid, boolean),
    loom_private.delete_wish(uuid, uuid), public.delete_wish(uuid, uuid),
    loom_private.claim_wish(uuid, uuid, bigint), public.claim_wish(uuid, uuid, bigint),
    loom_private.release_wish(uuid, uuid), public.release_wish(uuid, uuid),
    loom_private.set_wish_buyer(uuid, uuid, uuid), public.set_wish_buyer(uuid, uuid, uuid),
    loom_private.set_wish_paid_back(uuid, uuid, boolean), public.set_wish_paid_back(uuid, uuid, boolean),
    loom_private.remind_wish_givers(uuid, uuid), public.remind_wish_givers(uuid, uuid),
    loom_private.reveal_wish(uuid, uuid), public.reveal_wish(uuid, uuid),
    loom_private.save_gift_idea(uuid, uuid, bigint, uuid, text, text, boolean, date), public.save_gift_idea(uuid, uuid, bigint, uuid, text, text, boolean, date),
    loom_private.delete_gift_idea(uuid, uuid), public.delete_gift_idea(uuid, uuid),
    loom_private.save_wishlist_profile(uuid, integer, integer, text, uuid[]), public.save_wishlist_profile(uuid, integer, integer, text, uuid[])
    from public, anon, authenticated;
grant execute on function loom_private.household_wishlists(uuid), public.household_wishlists(uuid),
    loom_private.save_wish(uuid, uuid, bigint, text, text, text, bigint), public.save_wish(uuid, uuid, bigint, text, text, text, bigint),
    loom_private.receive_wish(uuid, uuid, boolean), public.receive_wish(uuid, uuid, boolean),
    loom_private.delete_wish(uuid, uuid), public.delete_wish(uuid, uuid),
    loom_private.claim_wish(uuid, uuid, bigint), public.claim_wish(uuid, uuid, bigint),
    loom_private.release_wish(uuid, uuid), public.release_wish(uuid, uuid),
    loom_private.set_wish_buyer(uuid, uuid, uuid), public.set_wish_buyer(uuid, uuid, uuid),
    loom_private.set_wish_paid_back(uuid, uuid, boolean), public.set_wish_paid_back(uuid, uuid, boolean),
    loom_private.remind_wish_givers(uuid, uuid), public.remind_wish_givers(uuid, uuid),
    loom_private.reveal_wish(uuid, uuid), public.reveal_wish(uuid, uuid),
    loom_private.save_gift_idea(uuid, uuid, bigint, uuid, text, text, boolean, date), public.save_gift_idea(uuid, uuid, bigint, uuid, text, text, boolean, date),
    loom_private.delete_gift_idea(uuid, uuid), public.delete_gift_idea(uuid, uuid),
    loom_private.save_wishlist_profile(uuid, integer, integer, text, uuid[]), public.save_wishlist_profile(uuid, integer, integer, text, uuid[])
    to authenticated, service_role;

commit;
