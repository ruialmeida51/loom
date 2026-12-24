begin;

-- Little Nest Guard and Up the Stairs became new games, so their scores count something else and
-- start again under their own names. The old names stay for phones that are not updated yet.
alter table public.game_scores drop constraint game_scores_game_check;
alter table public.game_scores add constraint game_scores_game_check check (game in (
    'quiet-colours', 'nest-guard', 'nest-guard-waves', 'button-box', 'dust-storm',
    'up-the-stairs', 'up-the-stairs-climbed', 'war-of-the-sheds', 'sock-match', 'tidy-up',
    'cat-runner'
));

commit;
