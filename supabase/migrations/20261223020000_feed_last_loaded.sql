begin;

-- last_fetched_at moves on every attempt, so it cannot say since when a feed is broken. For a feed
-- that is failing today that moment is not known; it stays empty until the feed loads again.
alter table public.feed_subscriptions add column last_loaded_at timestamptz;
update public.feed_subscriptions set last_loaded_at = last_fetched_at where last_error is null;

-- The new column is appended, so older clients keep reading the ones they know.
create or replace view public.feed_subscriptions_with_publisher with (security_invoker = true) as
select s.id, s.household_id, s.url, s.created_by, s.last_fetched_at, s.last_error, s.created_at,
    (
        select a.source from public.feed_articles a
        where a.subscription_id = s.id and a.household_id = s.household_id
        order by a.published_at desc, a.id desc limit 1
    ) as publisher,
    s.last_loaded_at
from public.feed_subscriptions s;

commit;
