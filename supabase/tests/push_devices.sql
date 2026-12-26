-- Two people, one phone. The first never signed out properly, so its token was still theirs.
begin;
insert into auth.users(id, email) values
    ('00000000-0000-4000-8000-00000000fa01', 'push-ana@example.test'),
    ('00000000-0000-4000-8000-00000000fa02', 'push-ben@example.test');
set role authenticated;
do $$
declare
    ana uuid := '00000000-0000-4000-8000-00000000fa01';
    ben uuid := '00000000-0000-4000-8000-00000000fa02';
    ana_phone uuid := '00000000-0000-4000-8000-00000000fa11';
    ana_tablet uuid := '00000000-0000-4000-8000-00000000fa12';
    ben_phone uuid := '00000000-0000-4000-8000-00000000fa13';
begin
    perform set_config('request.jwt.claim.sub', ana::text, true);
    perform public.create_household('Push home', 'EUR', 'UTC');
    perform public.register_push_device(ana_phone, 'token-of-the-shared-phone', 'fcm');
    perform public.register_push_device(ana_tablet, 'token-of-the-tablet', 'fcm');

    perform set_config('request.jwt.claim.sub', ben::text, true);
    begin
        perform public.register_push_device(ana_phone, 'token-of-the-shared-phone', 'fcm');
        raise exception 'Somebody else''s registration was taken over';
    exception when raise_exception then if sqlerrm <> 'Device access denied.' then raise; end if; end;
    perform public.register_push_device(ben_phone, 'token-of-the-shared-phone', 'fcm');
    perform public.register_push_device(ben_phone, 'token-of-the-shared-phone', 'fcm');
end $$;
reset role;
do $$ begin
    assert (select array_agg(user_id) from public.push_devices where token = 'token-of-the-shared-phone')
        = array['00000000-0000-4000-8000-00000000fa02'::uuid], 'The phone belongs to whoever is signed in on it';
    assert exists (select 1 from public.push_devices where token = 'token-of-the-tablet'), 'Other devices stay';
end $$;
-- The first person's news no longer reaches that phone.
insert into public.notifications(household_id, user_id, event_key, title, body, created_at)
select household_id, user_id, 'push-test', 'Title', 'Body', now() + interval '1 second'
from public.household_members where user_id = '00000000-0000-4000-8000-00000000fa01';
do $$ begin
    assert (select array_agg(token) from public.claim_notification_deliveries(50))
        = array['token-of-the-tablet'], 'Only a device that is still theirs is told';
end $$;
rollback;
