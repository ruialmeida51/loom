begin;
insert into auth.users(id, email) values
    ('00000000-0000-4000-8000-00000000f5a1', 'starter-reader@example.test');

do $$
begin
    assert (select count(*) from public.starter_meals) > 0;
    assert not exists (select key from public.starter_meals group by key having count(*) <> 2),
        'Every starter meal is there in both languages';
    assert not exists (select key from public.starter_meals
        group by key having count(distinct minutes) > 1 or count(distinct tags) > 1
            or count(distinct jsonb_array_length(ingredients)) > 1), 'Both languages say the same';
    assert not exists (select 1 from public.starter_meals m, jsonb_array_elements(m.ingredients) as line
        where coalesce(length(trim(line ->> 'name')), 0) not between 1 and 80
            or coalesce(length(line ->> 'amount'), 0) > 40), 'A home can save its own version of each';
end $$;

set role authenticated;
set request.jwt.claim.sub = '00000000-0000-4000-8000-00000000f5a1';
do $$
begin
    assert (select count(*) from public.starter_meals where language = 'pt') > 0;
    begin
        delete from public.starter_meals;
        raise exception 'Somebody signed in could delete the starter meals';
    exception when insufficient_privilege then null;
    end;
    begin
        update public.starter_meals set name = 'Mine';
        raise exception 'Somebody signed in could change the starter meals';
    exception when insufficient_privilege then null;
    end;
    begin
        insert into public.starter_meals(key, language, name, minutes, ingredients)
        values ('mine', 'en', 'Mine', 5, '[{"name": "Bread", "amount": "1"}]');
        raise exception 'Somebody signed in could add a starter meal';
    exception when insufficient_privilege then null;
    end;
end $$;
reset role;
set role anon;
do $$
begin
    perform 1 from public.starter_meals;
    raise exception 'Somebody signed out could read the starter meals';
exception when insufficient_privilege then null;
end $$;
reset role;
rollback;
