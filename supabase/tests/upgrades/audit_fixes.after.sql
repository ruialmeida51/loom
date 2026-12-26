begin;
do $$ begin
    assert (select payload from loom_private.management_operations where request_id = '00000000-0000-4000-8000-00000000fe01')
        = '{"action": "delete"}', 'The name of a deleted household is gone';
    assert (select payload ? 'member_id' from loom_private.management_operations where request_id = '00000000-0000-4000-8000-00000000fe02'),
        'Other records stay as they were';
end $$;
-- Asking again for a deletion from before still gets its answer.
set role authenticated;
set request.jwt.claim.sub = '00000000-0000-4000-8000-00000000fe11';
select public.delete_household('00000000-0000-4000-8000-00000000fe21', 'The Silvas', '00000000-0000-4000-8000-00000000fe01');
rollback;
delete from loom_private.management_operations where actor_id = '00000000-0000-4000-8000-00000000fe11';
