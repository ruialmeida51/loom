begin;

-- One way to be paid back: {"id", "kind", "value", "name"}, where the name is optional. Text only,
-- and nothing else inside, so that no app has to guess what a housemate's list holds.
create function loom_private.is_payment_option(p_option jsonb) returns boolean
language sql immutable set search_path = '' as $$
    select coalesce(
        jsonb_typeof(p_option) = 'object'
        and p_option - array['id', 'kind', 'value', 'name'] = '{}'::jsonb
        and jsonb_typeof(p_option -> 'id') = 'string'
        and jsonb_typeof(p_option -> 'kind') = 'string'
        and jsonb_typeof(p_option -> 'value') = 'string'
        and coalesce(jsonb_typeof(p_option -> 'name'), 'null') in ('string', 'null')
        and p_option ->> 'id' ~ '^[A-Za-z0-9-]{1,36}$'
        and (p_option ->> 'name' is null or (
            char_length(p_option ->> 'name') between 1 and 40
            and p_option ->> 'name' = btrim(p_option ->> 'name')
        ))
        and case p_option ->> 'kind'
            when 'mbway' then p_option ->> 'value' ~ '^\+[1-9][0-9]{7,14}$'
            when 'revolut' then p_option ->> 'value' ~ '^[a-z0-9][a-z0-9._-]{2,31}$'
            when 'paypal' then p_option ->> 'value' ~ '^[A-Za-z0-9]{1,20}$'
            when 'iban' then loom_private.is_iban(p_option ->> 'value')
            when 'other' then char_length(p_option ->> 'value') between 1 and 200
                and p_option ->> 'value' = btrim(p_option ->> 'value')
            else false
        end,
        false
    );
$$;
revoke all on function loom_private.is_payment_option(jsonb) from public, anon;
grant execute on function loom_private.is_payment_option(jsonb) to authenticated, service_role;

create function loom_private.is_payment_option_list(p_options jsonb) returns boolean
language sql immutable set search_path = '' as $$
    select case when jsonb_typeof(p_options) = 'array' then
        jsonb_array_length(p_options) <= 20
        and not exists (
            select 1 from jsonb_array_elements(p_options) as option
            where not loom_private.is_payment_option(option)
        )
        and jsonb_array_length(p_options) = (
            select count(distinct option ->> 'id') from jsonb_array_elements(p_options) as option
        )
    else false end;
$$;
revoke all on function loom_private.is_payment_option_list(jsonb) from public, anon;
grant execute on function loom_private.is_payment_option_list(jsonb) to authenticated, service_role;

-- As many ways as someone likes, their favourite first. The four columns stay for apps from before
-- the list, and hold the first of each kind.
alter table public.payment_handles add column options jsonb not null default '[]'::jsonb;

update public.payment_handles set options = (
    select coalesce(jsonb_agg(
        jsonb_build_object('id', way.kind, 'kind', way.kind, 'value', way.value) order by way.place
    ), '[]'::jsonb)
    from (values
        (1, 'mbway', mbway_phone),
        (2, 'revolut', revolut_username),
        (3, 'paypal', paypal_username),
        (4, 'iban', iban)
    ) as way(place, kind, value)
    where way.value is not null
);

alter table public.payment_handles
    add constraint payment_handles_options_check check (loom_private.is_payment_option_list(options));

create function loom_private.first_payment_option(p_options jsonb, p_kind text) returns text
language sql immutable set search_path = '' as $$
    select option ->> 'value'
    from jsonb_array_elements(p_options) with ordinality as listed(option, place)
    where option ->> 'kind' = p_kind
    order by place
    limit 1;
$$;
revoke all on function loom_private.first_payment_option(jsonb, text) from public, anon;
grant execute on function loom_private.first_payment_option(jsonb, text) to authenticated, service_role;

-- Keeps the list and the four columns saying the same, whichever of the two an app writes. An app
-- from before the list changes, adds or removes the first of a kind, and leaves the others alone.
create function loom_private.sync_payment_options() returns trigger
language plpgsql set search_path = '' as $$
declare
    v_kind text;
    v_column text;
    v_value text;
    v_place integer;
    v_only_columns_written boolean;
begin
    if jsonb_typeof(new.options) is distinct from 'array' then
        return new; -- The column's check refuses it.
    end if;
    v_only_columns_written := case tg_op
        when 'INSERT' then new.options = '[]'::jsonb
        else new.options = old.options
    end;
    if v_only_columns_written then
        for v_kind, v_column in values ('mbway', 'mbway_phone'), ('revolut', 'revolut_username'),
            ('paypal', 'paypal_username'), ('iban', 'iban') loop
            v_value := to_jsonb(new) ->> v_column;
            if tg_op = 'UPDATE' and v_value is not distinct from (to_jsonb(old) ->> v_column) then
                continue;
            end if;
            select place - 1 into v_place
            from jsonb_array_elements(new.options) with ordinality as listed(option, place)
            where option ->> 'kind' = v_kind order by place limit 1;
            if v_value is null then
                if v_place is not null then new.options := new.options - v_place; end if;
            elsif v_place is null then
                new.options := new.options || jsonb_build_object(
                    'id', gen_random_uuid(), 'kind', v_kind, 'value', v_value
                );
            else
                new.options := jsonb_set(
                    new.options, array[v_place::text, 'value'], to_jsonb(v_value)
                );
            end if;
        end loop;
    end if;
    new.mbway_phone := loom_private.first_payment_option(new.options, 'mbway');
    new.revolut_username := loom_private.first_payment_option(new.options, 'revolut');
    new.paypal_username := loom_private.first_payment_option(new.options, 'paypal');
    new.iban := loom_private.first_payment_option(new.options, 'iban');
    return new;
end;
$$;
revoke all on function loom_private.sync_payment_options() from public, anon, authenticated;

create trigger payment_options_sync before insert or update on public.payment_handles
    for each row execute function loom_private.sync_payment_options();

commit;
