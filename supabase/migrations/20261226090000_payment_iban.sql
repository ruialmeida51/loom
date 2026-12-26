begin;

-- Whether an IBAN is stored as it should be: upper case without spaces, and with check digits that
-- add up (ISO 7064 mod 97). It catches a mistyped account, not one that does not exist.
create function loom_private.is_iban(p_iban text) returns boolean
language sql immutable strict set search_path = '' as $$
    select case when p_iban ~ '^[A-Z]{2}[0-9]{2}[A-Z0-9]{11,30}$' then (
        select string_agg(
            case when symbol ~ '[0-9]' then symbol else (ascii(symbol) - 55)::text end,
            '' order by place)::numeric % 97 = 1
        from string_to_table(substr(p_iban, 5) || left(p_iban, 4), null)
            with ordinality as symbols(symbol, place)
    ) else false end;
$$;
revoke all on function loom_private.is_iban(text) from public, anon;
grant execute on function loom_private.is_iban(text) to authenticated, service_role;

-- A bank account to pay someone back into, optional like the other ways. The table's policies and
-- grants cover it: only its owner writes it, only people who share a household with them read it.
alter table public.payment_handles add column iban text check (loom_private.is_iban(iban));

commit;
