begin;
insert into auth.users(id, email) values
    ('00000000-0000-4000-8000-000000000d01', 'reorder-owner@example.test'),
    ('00000000-0000-4000-8000-000000000d02', 'reorder-outsider@example.test');
set role authenticated;
do $$
declare
    home uuid;
    list uuid;
    other uuid := '00000000-0000-4000-8000-000000000d20';
    a uuid := '00000000-0000-4000-8000-000000000d11';
    b uuid := '00000000-0000-4000-8000-000000000d12';
    c uuid := '00000000-0000-4000-8000-000000000d13';
    late uuid := '00000000-0000-4000-8000-000000000d14';
    versions bigint[];
    names text;
begin
    perform set_config('request.jwt.claim.sub', '00000000-0000-4000-8000-000000000d01', true);
    home := public.create_household('Reorder home', 'EUR', 'UTC');
    select id into list from public.shopping_lists where household_id = home;
    perform public.save_shopping_item(home, a, list, 'A', '', 'Other', false, false, false, 0);
    perform public.save_shopping_item(home, b, list, 'B', '', 'Other', false, false, false, 0);
    perform public.save_shopping_item(home, c, list, 'C', '', 'Other', false, false, false, 0);
    perform public.save_shopping_item(home, late, list, 'Late', '', 'Other', false, false, false, 0);
    select array_agg(version order by id) into versions from public.shopping_items where list_id = list;

    assert (select count(*) from public.reorder_shopping_items(home, list, array[c, a, b])) = 3, 'Moved rows come back';
    select string_agg(name, ',' order by position) into names from public.shopping_items where list_id = list;
    assert names = 'C,A,B,Late', 'Unlisted rows stay put, got ' || names;
    assert (select count(*) from public.reorder_shopping_items(home, list, array[c, a, b])) = 0, 'Repeating is harmless';
    assert (select count(*) from public.reorder_shopping_items(home, list, array[a, a, other, c])) = 2, 'Duplicates and unknown rows are ignored';
    select string_agg(name, ',' order by position) into names from public.shopping_items where list_id = list;
    assert names = 'A,C,B,Late', names;
    assert (select array_agg(version order by id) from public.shopping_items where list_id = list) = versions, 'Versions do not move';

    -- The reposition mode ends with the move, so ordinary edits and appends still work.
    perform public.save_shopping_item(home, a, list, 'A2', '', 'Other', false, false, false, versions[1]);
    perform public.save_shopping_item(home, other, list, 'End', '', 'Other', false, false, false, 0);
    select string_agg(name, ',' order by position) into names from public.shopping_items where list_id = list;
    assert names = 'A2,C,B,Late,End', names;

    perform set_config('request.jwt.claim.sub', '00000000-0000-4000-8000-000000000d02', true);
    begin
        perform public.reorder_shopping_items(home, list, array[b, a]);
        raise exception 'outsider reordered';
    exception when others then assert sqlerrm = 'shopping.message_household_access_denied', sqlerrm; end;
end $$;
rollback;
