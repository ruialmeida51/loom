begin;

-- A home keeps the name of somebody who left, so its records still make sense, but no longer sees
-- their picture. Sharing another home with them, or having them back, shows it again.
create or replace function loom_private.can_read_picture(p_path text) returns boolean
language sql stable security definer set search_path = '' as $$
    select exists(select 1 from public.profiles p where p.avatar_path = p_path
            and loom_private.shares_active_household(p.id))
        or exists(select 1 from public.households h where h.image_path = p_path
            and loom_private.is_member(h.id));
$$;

create or replace function loom_private.household_member_history(p_household_id uuid)
returns table(user_id uuid, display_name text, role text, active boolean, version bigint, avatar_path text)
language plpgsql stable security definer set search_path = '' as $$
begin
    if auth.uid() is null or not loom_private.is_member(p_household_id) then raise exception 'household.access_denied'; end if;
    return query select m.user_id, p.display_name, m.role, m.active, m.version,
            case when loom_private.shares_active_household(m.user_id) then p.avatar_path end
        from public.household_members m join public.profiles p on p.id = m.user_id
        where m.household_id = p_household_id order by m.joined_at;
end;
$$;

commit;
