begin;

-- Drag to reorder. The caller sends the order it shows; those rows trade the positions they already
-- hold. Rows it does not know about, such as one a housemate just added, stay where they are.
-- Grouping is unchanged: rows keep their parent, and versions do not move, so other edits stay valid.
create function loom_private.reorder_shopping_items(p_household_id uuid, p_list_id uuid, p_ids uuid[])
returns setof public.shopping_items language plpgsql security definer set search_path = '' as $$
begin
    if auth.uid() is null or not loom_private.is_member(p_household_id) then
        raise exception 'shopping.message_household_access_denied';
    end if;
    if p_ids is null or cardinality(p_ids) > 1000 then raise exception 'shopping.invalid_reposition'; end if;
    -- Share the lock insert_shopping_item_after takes, so moves and insertions cannot interleave.
    perform 1 from public.shopping_lists where id = p_list_id and household_id = p_household_id for update;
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
create function public.reorder_shopping_items(p_household_id uuid, p_list_id uuid, p_ids uuid[])
returns setof public.shopping_items language sql security invoker set search_path = '' as $$
    select * from loom_private.reorder_shopping_items(p_household_id, p_list_id, p_ids);
$$;
revoke all on function loom_private.reorder_shopping_items(uuid, uuid, uuid[]),
    public.reorder_shopping_items(uuid, uuid, uuid[]) from public, anon;
grant execute on function loom_private.reorder_shopping_items(uuid, uuid, uuid[]),
    public.reorder_shopping_items(uuid, uuid, uuid[]) to authenticated, service_role;

commit;
