begin;

-- Things a home needs to look up: the Wi-Fi, who to call, where the spare key is, bin days.
-- [value] is what a note is copied or called for: the password, or the phone number.
create table public.house_notes (
    id uuid primary key,
    household_id uuid not null references public.households(id) on delete cascade,
    kind text not null check (kind in ('wifi', 'contact', 'key', 'bins', 'other')),
    title text not null check (length(trim(title)) between 1 and 80),
    body text not null default '' check (length(body) <= 1000),
    value text not null default '' check (length(value) <= 120),
    created_by uuid not null references public.profiles(id),
    created_at timestamptz not null default now(),
    version bigint not null default 1
);
create index house_notes_household_idx on public.house_notes(household_id, created_at);
create index house_notes_creator_idx on public.house_notes(created_by);
alter table public.house_notes enable row level security;
revoke all on public.house_notes from public, anon, authenticated;
grant all on public.house_notes to service_role;
grant select on public.house_notes to authenticated;
create policy house_notes_read on public.house_notes for select to authenticated using(loom_private.is_member(household_id));

create function loom_private.save_house_note(
    p_household_id uuid,
    p_id uuid,
    p_version bigint,
    p_kind text,
    p_title text,
    p_body text,
    p_value text
) returns void
language plpgsql security definer set search_path = '' as $$
begin
    if auth.uid() is null or not loom_private.is_member(p_household_id) then
        raise exception 'notes.access_denied';
    end if;
    if p_version = 0 then
        if (select count(*) from public.house_notes where household_id = p_household_id) >= 200 then
            raise exception 'notes.too_many';
        end if;
        insert into public.house_notes(id, household_id, kind, title, body, value, created_by)
        values (p_id, p_household_id, p_kind, trim(p_title), trim(p_body), trim(p_value), auth.uid())
        -- Asking again after a lost reply is the same note.
        on conflict (id) do update set kind = excluded.kind, title = excluded.title,
            body = excluded.body, value = excluded.value
        where house_notes.household_id = p_household_id
            and house_notes.created_by = auth.uid() and house_notes.version = 1;
        if not found then raise exception 'notes.changed'; end if;
        return;
    end if;
    update public.house_notes set kind = p_kind, title = trim(p_title), body = trim(p_body),
        value = trim(p_value), version = version + 1
    where id = p_id and household_id = p_household_id and version = p_version;
    if not found then raise exception 'notes.changed'; end if;
end;
$$;
create function public.save_house_note(
    p_household_id uuid,
    p_id uuid,
    p_version bigint,
    p_kind text,
    p_title text,
    p_body text,
    p_value text
) returns void
language sql security invoker set search_path = '' as $$
    select loom_private.save_house_note(p_household_id, p_id, p_version, p_kind, p_title, p_body, p_value);
$$;

create function loom_private.delete_house_note(p_household_id uuid, p_id uuid, p_version bigint) returns void
language plpgsql security definer set search_path = '' as $$
begin
    if auth.uid() is null or not loom_private.is_member(p_household_id) then
        raise exception 'notes.access_denied';
    end if;
    delete from public.house_notes
    where id = p_id and household_id = p_household_id and version = p_version;
    if not found then raise exception 'notes.changed'; end if;
end;
$$;
create function public.delete_house_note(p_household_id uuid, p_id uuid, p_version bigint) returns void
language sql security invoker set search_path = '' as $$
    select loom_private.delete_house_note(p_household_id, p_id, p_version);
$$;

revoke all on function loom_private.save_house_note(uuid, uuid, bigint, text, text, text, text), public.save_house_note(uuid, uuid, bigint, text, text, text, text),
    loom_private.delete_house_note(uuid, uuid, bigint), public.delete_house_note(uuid, uuid, bigint)
    from public, anon, authenticated;
grant execute on function loom_private.save_house_note(uuid, uuid, bigint, text, text, text, text), public.save_house_note(uuid, uuid, bigint, text, text, text, text),
    loom_private.delete_house_note(uuid, uuid, bigint), public.delete_house_note(uuid, uuid, bigint)
    to authenticated, service_role;

commit;
