begin;
insert into auth.users(id, email) values
    ('00000000-0000-4000-8000-000000000a71', 'icons-owner@example.test'),
    ('00000000-0000-4000-8000-000000000a72', 'icons-outsider@example.test');
set role authenticated;
set request.jwt.claim.sub = '00000000-0000-4000-8000-000000000a71';
select set_config('loom.icons.home', public.create_household('Icon home', 'EUR', 'UTC')::text, true);
select public.save_expense_account(current_setting('loom.icons.home')::uuid,
    '00000000-0000-4000-8000-000000000a80', 'Porto', 'EUR',
    array['00000000-0000-4000-8000-000000000a71'::uuid], false, 0);
do $$
declare home uuid := current_setting('loom.icons.home')::uuid; trip uuid := '00000000-0000-4000-8000-000000000a80';
begin
    assert (select icon from public.expense_accounts_with_members where id = trip) is null, 'Accounts start without an icon';
    perform public.set_expense_account_icon(home, trip, 'gift');
    assert (select icon from public.expense_accounts_with_members where id = trip) = 'gift', 'A member sets the icon';
    perform public.set_expense_account_icon(home, home, 'nature');
    assert (select icon from public.expense_accounts where id = home) = 'nature', 'Everyday takes an icon too';
    perform public.set_expense_account_icon(home, trip, null);
    assert (select icon from public.expense_accounts where id = trip) is null, 'Clearing restores the default look';
    begin
        perform public.set_expense_account_icon(home, trip, 'rocket');
        raise exception 'An unknown icon was saved';
    exception when raise_exception then if sqlerrm <> 'expenses.invalid_account_icon' then raise; end if; end;

    -- The name and the icon in one call.
    perform public.save_expense_account_with_icon(home, trip, 'Porto trip', 'EUR', array[auth.uid()], false, 1, 'travel');
    assert (select name = 'Porto trip' and icon = 'travel' and version = 2 from public.expense_accounts where id = trip);
    perform public.save_expense_account_with_icon(home, trip, 'Porto trip', 'EUR', array[auth.uid()], false, 1, 'travel');
    assert (select version from public.expense_accounts where id = trip) = 2, 'The same edit sent again is one edit';
    begin
        perform public.save_expense_account_with_icon(home, trip, 'Lost', 'EUR', array[auth.uid()], false, 2, 'rocket');
        raise exception 'An unknown icon was saved with a name';
    exception when raise_exception then if sqlerrm <> 'expenses.invalid_account_icon' then raise; end if; end;
    begin
        perform public.save_expense_account_with_icon(home, trip, 'Lost', 'EUR', array[auth.uid()], false, 1, 'food');
        raise exception 'A stale edit was saved';
    exception when raise_exception then if sqlerrm <> 'expenses.record_changed' then raise; end if; end;
    assert (select name = 'Porto trip' and icon = 'travel' from public.expense_accounts where id = trip), 'Neither is saved without the other';
    -- The rename arrived, somebody chose another icon, and the rename is sent again.
    perform public.set_expense_account_icon(home, trip, 'nature');
    begin
        perform public.save_expense_account_with_icon(home, trip, 'Porto trip', 'EUR', array[auth.uid()], false, 1, 'travel');
        raise exception 'A repeated save undid an icon';
    exception when raise_exception then if sqlerrm <> 'expenses.record_changed' then raise; end if; end;
    assert (select icon = 'nature' and version = 2 from public.expense_accounts where id = trip), 'The later icon stays';
    perform public.set_expense_account_icon(home, trip, 'travel');
    perform public.save_expense_account_with_icon(home, trip, 'Porto', 'EUR', array[auth.uid()], true, 2);
    perform public.save_expense_account_with_icon(home, trip, 'Porto 2026', 'EUR', array[auth.uid()], true, 3);
    assert (select name = 'Porto 2026' and icon = 'travel' from public.expense_accounts where id = trip), 'An archived account is renamed and keeps its icon';
    perform public.save_expense_account_with_icon(home, '00000000-0000-4000-8000-000000000a81', 'Party', 'EUR', array[auth.uid()], false, 0, 'event');
    assert (select icon from public.expense_accounts where id = '00000000-0000-4000-8000-000000000a81') = 'event', 'A new account starts with its icon';
    perform public.save_expense_account_with_icon(home, '00000000-0000-4000-8000-000000000a81', 'Party', 'EUR', array[auth.uid()], false, 0, 'event');
    perform public.set_expense_account_icon(home, '00000000-0000-4000-8000-000000000a81', 'gift');
    begin
        perform public.save_expense_account_with_icon(home, '00000000-0000-4000-8000-000000000a81', 'Party', 'EUR', array[auth.uid()], false, 0, 'event');
        raise exception 'Adding an account again undid its icon';
    exception when raise_exception then if sqlerrm <> 'expenses.record_changed' then raise; end if; end;
    assert (select icon from public.expense_accounts where id = '00000000-0000-4000-8000-000000000a81') = 'gift', 'The later icon stays';
end;
$$;
set request.jwt.claim.sub = '00000000-0000-4000-8000-000000000a72';
do $$
begin
    perform public.set_expense_account_icon(current_setting('loom.icons.home')::uuid,
        '00000000-0000-4000-8000-000000000a80', 'pets');
    raise exception 'An outsider changed an icon';
exception when raise_exception then if sqlerrm <> 'expenses.account_access_denied' then raise; end if;
end;
$$;
do $$
begin
    perform public.save_expense_account_with_icon(current_setting('loom.icons.home')::uuid,
        '00000000-0000-4000-8000-000000000a80', 'Porto 2026', 'EUR', array['00000000-0000-4000-8000-000000000a71'::uuid], true, 3, 'pets');
    raise exception 'An outsider changed an account';
exception when raise_exception then if sqlerrm <> 'expenses.account_access_denied' then raise; end if;
end;
$$;
rollback;
