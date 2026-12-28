begin;
insert into auth.users(id, email) values
    ('00000000-0000-4000-8000-00000000f2a1', 'game-owner@example.test'),
    ('00000000-0000-4000-8000-00000000f2a2', 'game-member@example.test'),
    ('00000000-0000-4000-8000-00000000f2a3', 'game-third@example.test'),
    ('00000000-0000-4000-8000-00000000f2a4', 'game-outsider@example.test');
set role authenticated;
set request.jwt.claim.sub = '00000000-0000-4000-8000-00000000f2a1';
select set_config('loom.test.home', public.create_household('Games home', 'EUR', 'Europe/Lisbon')::text, true);
select set_config('loom.test.invite', public.create_household_invite(current_setting('loom.test.home')::uuid), true);
set request.jwt.claim.sub = '00000000-0000-4000-8000-00000000f2a2';
select public.redeem_household_invitation(current_setting('loom.test.invite'));
set request.jwt.claim.sub = '00000000-0000-4000-8000-00000000f2a1';
select set_config('loom.test.invite', public.create_household_invite(current_setting('loom.test.home')::uuid), true);
set request.jwt.claim.sub = '00000000-0000-4000-8000-00000000f2a3';
select public.redeem_household_invitation(current_setting('loom.test.invite'));

create function pg_temp.fails_with(p_sql text, p_error text) returns boolean language plpgsql as $$
begin
    execute p_sql;
    return false;
exception when others then
    if sqlerrm <> p_error then raise exception 'Expected %, got %', p_error, sqlerrm; end if;
    return true;
end;
$$;
create function pg_temp.sign_in(p_user uuid) returns void language sql as $$
    select set_config('request.jwt.claim.sub', p_user::text, true);
$$;

do $$
declare
    home uuid := current_setting('loom.test.home')::uuid;
    ana uuid := '00000000-0000-4000-8000-00000000f2a1';
    ben uuid := '00000000-0000-4000-8000-00000000f2a2';
    outsider uuid := '00000000-0000-4000-8000-00000000f2a4';
begin
    perform pg_temp.sign_in(ana);
    perform public.save_game_score(home, 'cat-runner-levels', 12);
    perform public.save_game_score(home, 'cat-runner-levels', 3);
    -- The games that began again keep their new score apart from the old one.
    perform public.save_game_score(home, 'nest-guard', 60);
    perform public.save_game_score(home, 'nest-guard-waves', 12);
    perform public.save_game_score(home, 'up-the-stairs-climbed', 9);
    assert (select best from public.game_scores where game = 'nest-guard-waves') = 12, 'An old score never counts for the new game';
    assert (select best from public.game_scores where user_id = ana and game = 'cat-runner-levels') = 12, 'A best never goes down';
    perform pg_temp.sign_in(ben);
    perform public.save_game_score(home, 'cat-runner-levels', 15);
    perform public.save_game_score(home, 'tidy-up', 12);
    assert (select array_agg(best order by best) from public.game_scores where game = 'cat-runner-levels') = array[12, 15],
        'Everyone at home sees both, and nobody changes what somebody else did';
    assert pg_temp.fails_with(format('select public.save_game_score(%L, ''chess'', 5)', home),
        'new row for relation "game_scores" violates check constraint "game_scores_game_check"');
    assert pg_temp.fails_with(format('select public.save_game_score(%L, ''tidy-up'', 0)', home),
        'new row for relation "game_scores" violates check constraint "game_scores_best_check"');
    assert pg_temp.fails_with('update public.game_scores set best = 9', 'permission denied for table game_scores'),
        'Scores are only written through the checked function';
    perform pg_temp.sign_in(outsider);
    assert not exists (select 1 from public.game_scores), 'Outsiders see nothing';
    assert pg_temp.fails_with(format('select public.save_game_score(%L, ''tidy-up'', 5)', home), 'games.access_denied');
end $$;
rollback;
