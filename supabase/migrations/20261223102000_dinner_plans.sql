begin;

-- Meals a home added itself. The starter meals live in the app, in both languages; editing one
-- saves the home's own version of it, and [starter_key] says which it stands in for.
create table public.dinner_meals (
    id uuid primary key,
    household_id uuid not null references public.households(id) on delete cascade,
    starter_key text check (length(starter_key) <= 40),
    name text not null check (length(trim(name)) between 1 and 80),
    minutes integer check (minutes between 1 and 1440),
    serves integer not null default 4 check (serves between 1 and 24),
    ingredients jsonb not null default '[]'
        check (jsonb_typeof(ingredients) = 'array' and jsonb_array_length(ingredients) <= 50),
    notes text not null default '' check (length(notes) <= 2000),
    loved_by uuid[] not null default '{}',
    created_by uuid not null references public.profiles(id),
    created_at timestamptz not null default now(),
    version bigint not null default 1,
    unique (household_id, starter_key)
);
create index dinner_meals_household_idx on public.dinner_meals(household_id, name);
create index dinner_meals_creator_idx on public.dinner_meals(created_by);
-- One line per evening. [title] is kept beside the meal, so deleting a meal does not blank the
-- weeks it was cooked in.
create table public.dinner_days (
    id uuid primary key default gen_random_uuid(),
    household_id uuid not null references public.households(id) on delete cascade,
    day date not null,
    kind text not null check (kind in ('meal', 'leftovers', 'away')),
    meal_id uuid references public.dinner_meals(id) on delete set null,
    starter_key text check (length(starter_key) <= 40),
    title text not null default '' check (length(title) <= 80),
    cook_id uuid references public.profiles(id),
    unique (household_id, day)
);
create index dinner_days_meal_idx on public.dinner_days(meal_id);
create index dinner_days_cook_idx on public.dinner_days(cook_id);
alter table public.dinner_meals enable row level security;
revoke all on public.dinner_meals from public, anon, authenticated;
grant all on public.dinner_meals to service_role;
grant select on public.dinner_meals to authenticated;
create policy dinner_meals_read on public.dinner_meals for select to authenticated using(loom_private.is_member(household_id));
alter table public.dinner_days enable row level security;
revoke all on public.dinner_days from public, anon, authenticated;
grant all on public.dinner_days to service_role;
grant select on public.dinner_days to authenticated;
create policy dinner_days_read on public.dinner_days for select to authenticated using(loom_private.is_member(household_id));

-- Dinners still to come lose their cook when that person leaves.
create function loom_private.free_dinners_on_leaving() returns trigger
language plpgsql security definer set search_path = '' as $$
begin
    update public.dinner_days set cook_id = null
    where household_id = new.household_id and cook_id = new.user_id and day >= current_date - 1;
    return new;
end;
$$;
create trigger household_members_free_dinners after update of active on public.household_members
    for each row when (old.active and not new.active)
    execute function loom_private.free_dinners_on_leaving();
revoke all on function loom_private.free_dinners_on_leaving() from public, anon, authenticated;

create function loom_private.save_dinner_meal(
    p_household_id uuid,
    p_id uuid,
    p_version bigint,
    p_starter_key text,
    p_name text,
    p_minutes integer,
    p_serves integer,
    p_ingredients jsonb,
    p_notes text,
    p_loved_by uuid[]
) returns void
language plpgsql security definer set search_path = '' as $$
begin
    if auth.uid() is null or not loom_private.is_member(p_household_id) then
        raise exception 'dinner.access_denied';
    end if;
    if exists (select 1 from unnest(p_loved_by) as lover(id) where not exists (
        select 1 from public.household_members m
        where m.household_id = p_household_id and m.user_id = lover.id)) then
        raise exception 'dinner.not_a_member';
    end if;
    if exists (select 1 from jsonb_array_elements(p_ingredients) as line
        where coalesce(length(trim(line ->> 'name')), 0) not between 1 and 80
            or coalesce(length(line ->> 'amount'), 0) > 40) then
        raise exception 'dinner.invalid_ingredient';
    end if;
    if p_version = 0 then
        if (select count(*) from public.dinner_meals where household_id = p_household_id) >= 500 then
            raise exception 'dinner.too_many';
        end if;
        -- Somebody else may have changed the same starting meal a moment ago.
        if exists (select 1 from public.dinner_meals where household_id = p_household_id
            and starter_key = p_starter_key and id <> p_id) then
            raise exception 'dinner.changed';
        end if;
        insert into public.dinner_meals(id, household_id, starter_key, name, minutes, serves,
            ingredients, notes, loved_by, created_by)
        values (p_id, p_household_id, p_starter_key, trim(p_name), p_minutes, p_serves,
            p_ingredients, trim(p_notes), p_loved_by, auth.uid())
        -- Asking again after a lost reply is the same meal.
        on conflict (id) do update set name = excluded.name, minutes = excluded.minutes,
            serves = excluded.serves, ingredients = excluded.ingredients, notes = excluded.notes,
            loved_by = excluded.loved_by
        where dinner_meals.household_id = p_household_id
            and dinner_meals.created_by = auth.uid() and dinner_meals.version = 1;
        if not found then raise exception 'dinner.changed'; end if;
        return;
    end if;
    update public.dinner_meals set name = trim(p_name), minutes = p_minutes, serves = p_serves,
        ingredients = p_ingredients, notes = trim(p_notes), loved_by = p_loved_by,
        version = version + 1
    where id = p_id and household_id = p_household_id and version = p_version;
    if not found then raise exception 'dinner.changed'; end if;
end;
$$;
create function public.save_dinner_meal(
    p_household_id uuid,
    p_id uuid,
    p_version bigint,
    p_starter_key text,
    p_name text,
    p_minutes integer,
    p_serves integer,
    p_ingredients jsonb,
    p_notes text,
    p_loved_by uuid[]
) returns void
language sql security invoker set search_path = '' as $$
    select loom_private.save_dinner_meal(p_household_id, p_id, p_version, p_starter_key, p_name, p_minutes, p_serves, p_ingredients, p_notes, p_loved_by);
$$;

create function loom_private.delete_dinner_meal(p_household_id uuid, p_id uuid, p_version bigint) returns void
language plpgsql security definer set search_path = '' as $$
begin
    if auth.uid() is null or not loom_private.is_member(p_household_id) then
        raise exception 'dinner.access_denied';
    end if;
    delete from public.dinner_meals
    where id = p_id and household_id = p_household_id and version = p_version;
    if not found then raise exception 'dinner.changed'; end if;
end;
$$;
create function public.delete_dinner_meal(p_household_id uuid, p_id uuid, p_version bigint) returns void
language sql security invoker set search_path = '' as $$
    select loom_private.delete_dinner_meal(p_household_id, p_id, p_version);
$$;

create function loom_private.plan_dinners(p_household_id uuid, p_days jsonb) returns void
language plpgsql security definer set search_path = '' as $$
declare entry record;
begin
    if auth.uid() is null or not loom_private.is_member(p_household_id) then
        raise exception 'dinner.access_denied';
    end if;
    if jsonb_typeof(p_days) <> 'array' or jsonb_array_length(p_days) not between 1 and 14 then
        raise exception 'dinner.invalid_plan';
    end if;
    for entry in select * from jsonb_to_recordset(p_days) as given(
        day date, kind text, meal_id uuid, starter_key text, title text, cook_id uuid,
        only_if_empty boolean) loop
        -- What somebody planned a moment ago is not replaced by a suggestion.
        if entry.only_if_empty and exists (select 1 from public.dinner_days
            where household_id = p_household_id and day = entry.day) then continue; end if;
        -- No kind clears the day.
        if entry.kind is null then
            delete from public.dinner_days where household_id = p_household_id and day = entry.day;
            continue;
        end if;
        if entry.cook_id is not null and not exists (select 1 from public.household_members
            where household_id = p_household_id and user_id = entry.cook_id and active) then
            raise exception 'dinner.not_a_member';
        end if;
        if entry.meal_id is not null and not exists (select 1 from public.dinner_meals
            where id = entry.meal_id and household_id = p_household_id) then
            raise exception 'dinner.not_found';
        end if;
        insert into public.dinner_days(household_id, day, kind, meal_id, starter_key, title, cook_id)
        values (p_household_id, entry.day, entry.kind, entry.meal_id, entry.starter_key,
            coalesce(trim(entry.title), ''), entry.cook_id)
        on conflict (household_id, day) do update set kind = excluded.kind,
            meal_id = excluded.meal_id, starter_key = excluded.starter_key,
            title = excluded.title, cook_id = excluded.cook_id;
    end loop;
end;
$$;
create function public.plan_dinners(p_household_id uuid, p_days jsonb) returns void
language sql security invoker set search_path = '' as $$
    select loom_private.plan_dinners(p_household_id, p_days);
$$;

revoke all on function loom_private.save_dinner_meal(uuid, uuid, bigint, text, text, integer, integer, jsonb, text, uuid[]), public.save_dinner_meal(uuid, uuid, bigint, text, text, integer, integer, jsonb, text, uuid[]),
    loom_private.delete_dinner_meal(uuid, uuid, bigint), public.delete_dinner_meal(uuid, uuid, bigint),
    loom_private.plan_dinners(uuid, jsonb), public.plan_dinners(uuid, jsonb)
    from public, anon, authenticated;
grant execute on function loom_private.save_dinner_meal(uuid, uuid, bigint, text, text, integer, integer, jsonb, text, uuid[]), public.save_dinner_meal(uuid, uuid, bigint, text, text, integer, integer, jsonb, text, uuid[]),
    loom_private.delete_dinner_meal(uuid, uuid, bigint), public.delete_dinner_meal(uuid, uuid, bigint),
    loom_private.plan_dinners(uuid, jsonb), public.plan_dinners(uuid, jsonb)
    to authenticated, service_role;

commit;
