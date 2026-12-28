begin;

-- The Cat Did It has levels now instead of one long roof, so its score counts finished levels and
-- starts again under its own name. The old name stays for phones that are not updated yet.
alter table public.game_scores drop constraint game_scores_game_check;
alter table public.game_scores add constraint game_scores_game_check check (game in (
    'quiet-colours', 'nest-guard', 'nest-guard-waves', 'button-box', 'dust-storm',
    'up-the-stairs', 'up-the-stairs-climbed', 'war-of-the-sheds', 'sock-match', 'tidy-up',
    'cat-runner', 'cat-runner-levels'
));

commit;
