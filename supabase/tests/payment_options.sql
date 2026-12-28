begin;
insert into auth.users(id, email) values
    ('00000000-0000-4000-8000-000000000f11', 'options-alex@example.test'),
    ('00000000-0000-4000-8000-000000000f12', 'options-outsider@example.test');
set role authenticated;
set request.jwt.claim.sub = '00000000-0000-4000-8000-000000000f11';

-- The way the app saves it: only the list. The columns older apps read follow the first of a kind.
insert into public.payment_handles(user_id, options) values ('00000000-0000-4000-8000-000000000f11', '[
    {"id":"a","kind":"iban","value":"PT50000201231234567890154","name":"Joint account"},
    {"id":"b","kind":"other","value":"Cash, in the kitchen drawer","name":null},
    {"id":"c","kind":"iban","value":"DE89370400440532013000"},
    {"id":"d","kind":"mbway","value":"+351912345678"}]');
do $$
declare
    v_row public.payment_handles;
begin
    select * into v_row from public.payment_handles where user_id = '00000000-0000-4000-8000-000000000f11';
    assert v_row.iban = 'PT50000201231234567890154', 'Older apps read the first IBAN';
    assert v_row.mbway_phone = '+351912345678', 'Older apps read the phone';
    assert v_row.paypal_username is null, 'What is not in the list is empty for older apps';
end;
$$;

-- An older app saves its four fields: one changed, one added, one emptied. The rest stays.
insert into public.payment_handles(user_id, mbway_phone, revolut_username, paypal_username, iban)
values ('00000000-0000-4000-8000-000000000f11', null, null, 'AlexS', 'GB29NWBK60161331926819')
on conflict (user_id) do update set mbway_phone = excluded.mbway_phone,
    revolut_username = excluded.revolut_username, paypal_username = excluded.paypal_username,
    iban = excluded.iban;
do $$
declare
    v_options jsonb;
begin
    select options into v_options from public.payment_handles
    where user_id = '00000000-0000-4000-8000-000000000f11';
    assert jsonb_array_length(v_options) = 4, 'One went and one came';
    assert v_options -> 0 = '{"id":"a","kind":"iban","value":"GB29NWBK60161331926819","name":"Joint account"}'::jsonb,
        'The first IBAN changed and kept its name and place';
    assert v_options -> 1 ->> 'value' = 'Cash, in the kitchen drawer', 'Free text is left alone';
    assert v_options -> 2 ->> 'value' = 'DE89370400440532013000', 'The second IBAN is left alone';
    assert v_options -> 3 ->> 'kind' = 'paypal' and v_options -> 3 ->> 'value' = 'AlexS', 'PayPal was added last';
end;
$$;

-- The app saves the list again, in another order.
insert into public.payment_handles(user_id, options) values ('00000000-0000-4000-8000-000000000f11', '[
    {"id":"c","kind":"iban","value":"DE89370400440532013000"},
    {"id":"a","kind":"iban","value":"GB29NWBK60161331926819","name":"Joint account"}]')
on conflict (user_id) do update set options = excluded.options;
do $$
declare
    v_row public.payment_handles;
begin
    select * into v_row from public.payment_handles where user_id = '00000000-0000-4000-8000-000000000f11';
    assert v_row.iban = 'DE89370400440532013000' and v_row.paypal_username is null, 'The new favourite comes first';
    assert jsonb_array_length(v_row.options) = 2, 'What was removed is gone';
end;
$$;

-- An older app removes the IBAN it sees; the next one takes its place.
update public.payment_handles set iban = null where user_id = '00000000-0000-4000-8000-000000000f11';
do $$
begin
    assert (select iban from public.payment_handles where user_id = '00000000-0000-4000-8000-000000000f11')
        = 'GB29NWBK60161331926819', 'The next IBAN is the first now';
end;
$$;

do $$
declare
    bad jsonb;
begin
    foreach bad in array array[
        '{}', 'null', '"text"', '[1]', '[null]', '[{}]', '[{"id":"a","kind":"iban"}]',
        '[{"id":"a","kind":"iban","value":"PT51000201231234567890154"}]',
        '[{"id":"a","kind":"mbway","value":"912345678"}]',
        '[{"id":"a","kind":"revolut","value":"has space"}]',
        '[{"id":"a","kind":"paypal","value":"has-dash"}]',
        '[{"id":"a","kind":"bitcoin","value":"x"}]',
        '[{"id":"a","kind":"other","value":""}]', '[{"id":"a","kind":"other","value":" x"}]',
        '[{"id":"a","kind":"other","value":5}]', '[{"id":"a","kind":"other","value":"x","name":5}]',
        '[{"id":"a","kind":"other","value":"x","name":""}]',
        '[{"id":"a","kind":"other","value":"x","more":"y"}]',
        '[{"id":5,"kind":"other","value":"x"}]', '[{"kind":"other","value":"x"}]',
        '[{"id":"a","kind":"other","value":"x"},{"id":"a","kind":"other","value":"y"}]'
    ]::jsonb[] loop
        begin
            update public.payment_handles set options = bad
            where user_id = '00000000-0000-4000-8000-000000000f11';
            raise exception 'A malformed list was saved: %', bad;
        exception when check_violation then null; end;
    end loop;
    begin
        update public.payment_handles set options = (
            select jsonb_agg(jsonb_build_object('id', n::text, 'kind', 'other', 'value', 'x'))
            from generate_series(1, 21) as n
        ) where user_id = '00000000-0000-4000-8000-000000000f11';
        raise exception 'More than twenty were saved';
    exception when check_violation then null; end;
    begin
        update public.payment_handles set options = jsonb_build_array(
            jsonb_build_object('id', 'a', 'kind', 'other', 'value', repeat('x', 201))
        ) where user_id = '00000000-0000-4000-8000-000000000f11';
        raise exception 'A text that is too long was saved';
    exception when check_violation then null; end;
end;
$$;

-- The list is covered by the same rules as the rest of the row.
set request.jwt.claim.sub = '00000000-0000-4000-8000-000000000f12';
do $$
begin
    assert (select count(options) from public.payment_handles) = 0, 'Outsiders see no list';
    update public.payment_handles set options = '[]' where user_id = '00000000-0000-4000-8000-000000000f11';
    assert not found, 'Outsiders change no list';
end;
$$;
rollback;
