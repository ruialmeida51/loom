begin;

-- The best each person has done in each game, for the high scores at home. Nothing else about how
-- or when somebody plays leaves their phone.
create table public.game_scores (
    household_id uuid not null references public.households(id) on delete cascade,
    user_id uuid not null references public.profiles(id) on delete cascade,
    game text not null check (game in (
        'quiet-colours', 'nest-guard', 'button-box', 'dust-storm', 'up-the-stairs',
        'war-of-the-sheds', 'sock-match', 'tidy-up', 'cat-runner'
    )),
    best integer not null check (best > 0),
    primary key (household_id, user_id, game)
);
create index game_scores_user_idx on public.game_scores(user_id);
alter table public.game_scores enable row level security;
revoke all on public.game_scores from public, anon, authenticated;
grant all on public.game_scores to service_role;
grant select on public.game_scores to authenticated;
create policy game_scores_read on public.game_scores for select to authenticated using(loom_private.is_member(household_id));

-- A best never goes down, so two phones may send in any order.
create function loom_private.save_game_score(p_household_id uuid, p_game text, p_best integer) returns void
language plpgsql security definer set search_path = '' as $$
begin
    if auth.uid() is null or not loom_private.is_member(p_household_id) then
        raise exception 'games.access_denied';
    end if;
    insert into public.game_scores(household_id, user_id, game, best)
    values (p_household_id, auth.uid(), p_game, p_best)
    on conflict (household_id, user_id, game) do update set best = excluded.best
    where game_scores.best < excluded.best;
end;
$$;
create function public.save_game_score(p_household_id uuid, p_game text, p_best integer) returns void
language sql security invoker set search_path = '' as $$
    select loom_private.save_game_score(p_household_id, p_game, p_best);
$$;

revoke all on function loom_private.save_game_score(uuid, text, integer), public.save_game_score(uuid, text, integer)
    from public, anon, authenticated;
grant execute on function loom_private.save_game_score(uuid, text, integer), public.save_game_score(uuid, text, integer)
    to authenticated, service_role;

commit;
