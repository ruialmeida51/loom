-- A household deleted before names stopped being kept.
insert into loom_private.management_operations(request_id, actor_id, household_id, payload, result) values
    ('00000000-0000-4000-8000-00000000fe01', '00000000-0000-4000-8000-00000000fe11', '00000000-0000-4000-8000-00000000fe21',
        '{"action": "delete", "name": "The Silvas"}', '{}'),
    ('00000000-0000-4000-8000-00000000fe02', '00000000-0000-4000-8000-00000000fe11', '00000000-0000-4000-8000-00000000fe21',
        '{"action": "leave", "member_id": "00000000-0000-4000-8000-00000000fe11", "version": 1}', '{}');
