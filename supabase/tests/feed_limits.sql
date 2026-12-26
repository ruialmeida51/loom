begin;
insert into auth.users(id, email) values
    ('00000000-0000-4000-8000-00000000fc01', 'feeds-many@example.test'),
    ('00000000-0000-4000-8000-00000000fc02', 'feeds-few@example.test');
set role authenticated;
do $$
declare home uuid; other uuid;
begin
    perform set_config('request.jwt.claim.sub', '00000000-0000-4000-8000-00000000fc01', true);
    home := public.create_household('Many feeds', 'EUR', 'UTC');
    perform set_config('loom.test.home', home::text, true);
    begin
        insert into public.feed_subscriptions(id, household_id, url, created_by)
        select gen_random_uuid(), home, 'https://hnrss.org/newest?q=' || n, auth.uid() from generate_series(1, 51) as n;
        raise exception 'One request followed 51 feeds';
    exception when raise_exception then if sqlerrm <> 'feed.too_many' then raise; end if; end;
    insert into public.feed_subscriptions(id, household_id, url, created_by)
    select gen_random_uuid(), home, 'https://hnrss.org/newest?q=' || n, auth.uid() from generate_series(1, 50) as n;
    begin
        insert into public.feed_subscriptions(id, household_id, url, created_by)
        values (gen_random_uuid(), home, 'https://hnrss.org/best', auth.uid());
        raise exception 'A 51st feed was followed';
    exception when raise_exception then if sqlerrm <> 'feed.too_many' then raise; end if; end;
    begin
        insert into public.feed_subscriptions(id, household_id, url, created_by)
        values (gen_random_uuid(), home, 'https://hnrss.org/newest?q=3', auth.uid());
        raise exception 'A feed was followed twice';
    exception when unique_violation then
        -- The app knows this one by the name of its key.
        assert sqlerrm like '%"feed_subscriptions_household_id_url_key"%', sqlerrm;
    end;
    perform public.update_feed_subscription(home, id, url, gen_random_uuid(), 'https://hnrss.org/best')
    from public.feed_subscriptions where url like '%q=7';
    assert (select count(*) from public.feed_subscriptions) = 50, 'An address can still be corrected at the limit';
    delete from public.feed_subscriptions where url like '%q=8';
    insert into public.feed_subscriptions(id, household_id, url, created_by)
    values ('00000000-0000-4000-8000-00000000fc10', home, 'https://hnrss.org/ask', auth.uid());

    perform set_config('request.jwt.claim.sub', '00000000-0000-4000-8000-00000000fc02', true);
    other := public.create_household('Few feeds', 'EUR', 'UTC');
    insert into public.feed_subscriptions(id, household_id, url, created_by)
    values ('00000000-0000-4000-8000-00000000fc20', other, 'https://hnrss.org/ask', auth.uid());
    begin
        perform public.delete_old_articles('00000000-0000-4000-8000-00000000fc20', now(), '{}');
        raise exception 'A person deleted stories';
    exception when insufficient_privilege then null; end;
end $$;
reset role;

insert into public.feed_articles(subscription_id, household_id, guid, title, url, source, published_at)
select s.id, s.household_id, age::text, 'Story', 'https://example.test/' || age, 'Source', now() - age * interval '1 day'
from public.feed_subscriptions s cross join (values (1), (89), (91), (400)) as ages(age)
where s.id in ('00000000-0000-4000-8000-00000000fc10', '00000000-0000-4000-8000-00000000fc20');
insert into public.article_reads(article_id, user_id)
select id, '00000000-0000-4000-8000-00000000fc01' from public.feed_articles
where subscription_id = '00000000-0000-4000-8000-00000000fc10';
set role service_role;
do $$ begin
    assert public.delete_old_articles('00000000-0000-4000-8000-00000000fc10', now() - interval '90 days', array['400', '1']) = 1;
    assert (select array_agg(guid order by guid) from public.feed_articles where subscription_id = '00000000-0000-4000-8000-00000000fc10')
        = array['1', '400', '89'], 'An old story the feed still lists stays';
    assert (select count(*) from public.article_reads) = 3, 'And stays read';
    assert public.delete_old_articles('00000000-0000-4000-8000-00000000fc10', now() - interval '90 days', '{}') = 1;
    assert public.delete_old_articles('00000000-0000-4000-8000-00000000fc10', now() - interval '90 days', '{}') = 0;
    assert public.delete_old_articles('00000000-0000-4000-8000-00000000fc20', null, '{}') = 0, 'No date deletes nothing';
    assert public.delete_old_articles('00000000-0000-4000-8000-00000000fc20', now(), null) = 0, 'Not knowing what is listed deletes nothing';
end $$;
reset role;
do $$ begin
    assert (select array_agg(guid order by guid) from public.feed_articles where subscription_id = '00000000-0000-4000-8000-00000000fc10')
        = array['1', '89'], 'Recent stories stay';
    assert (select count(*) from public.article_reads) = 2, 'Read marks go with their story';
    assert (select count(*) from public.feed_articles where subscription_id = '00000000-0000-4000-8000-00000000fc20') = 4,
        'Another feed is left alone';
end $$;
rollback;
