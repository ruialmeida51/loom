# Supabase setup

Loom’s existing project is [the Loom dashboard](https://supabase.com/dashboard/project/eeyfhmlyopuobtgdfbql). App configuration uses its project URL and **publishable** API key. The repository includes these public client values in `config/loom-public.properties`. Override them in the gitignored `loom.properties`, or set `SUPABASE_URL` and `SUPABASE_PUBLISHABLE_KEY` in your build environment. Server keys are never included in client configuration.

The source contains schema, policies, transaction functions, worker queues, and Edge Functions. `loom_private` and `loom_legacy` must stay outside the Data API’s exposed schema list; only `public` is needed.

## CLI and migrations

Use Supabase CLI **3.1.0**, or inspect the help for another version before changing commands. CLI v3 targets local databases by default and requires an explicit hosted target for hosted mutations.

```sh
supabase start
supabase db push
```

For a hosted deployment, link the intended project and use `supabase db push --remote` after reviewing the migration list. The first migration retires the old prototype. Its table names are specific to the unused Loom prototype; review it when adopting this repository for another existing database.

## Functions and scheduled work

Deploy `refresh-feed` and `household-worker`. Both implement their own authentication; their platform JWT gateway setting is disabled so new API-key formats and server scheduling work consistently. The feed function validates the user’s token and membership. Worker calls require a high-entropy secret verified with a server-only database RPC.

Apply `supabase/schedules.sql` after setting the SQL session variable `loom.project_url` to the project’s HTTPS API URL. It creates/retains a random secret in Vault, registers its hash, stores the two function URLs in Vault, and schedules household work every minute and feed refresh every 30 minutes. No worker secret is committed or returned.

The worker looks only at bills due on the household's own date, and deletes notifications older than 30 days, at most 500 a run. Those that said a wish was removed stay: their event key keeps `let_go_of_hidden_wishes` from saying it again. It creates due recurring expenses, saves closed-month statements, and processes push deliveries. Duplicate runs preserve expense/notification identity. The feed worker processes the oldest subscriptions first, with bounded batches and fetch timeouts. A household can follow 50 feeds. Stories older than 90 days are not saved, and a feed that refreshed loses those it has, except the ones it still lists (up to 100, as many as are read), so that none comes back as unread. A source that publishes rarely can look empty.

## Google sign-in

Google is Loom’s primary sign-in option. Supabase is still the account/session authority; the app opens the system browser and exchanges the returned authorization code using PKCE. No Google client secret or server key belongs in the app. The verifier and session use encrypted native storage, and a callback arriving before the application graph starts is queued until its authentication source is ready.

In [Supabase → Authentication → URL Configuration](https://supabase.com/dashboard/project/eeyfhmlyopuobtgdfbql/auth/url-configuration), allow the exact redirect `com.eyther.lumbridge://auth/callback`. Android registers that scheme/host/path and forwards initial/new intents. iOS registers the scheme and forwards SwiftUI `onOpenURL` events. The project’s Google provider was already enabled and its anonymous authorization request redirects to Google using `https://eeyfhmlyopuobtgdfbql.supabase.co/auth/v1/callback`; retain that URL in the Google web OAuth client’s authorized redirects.

The native callback allowlist was added in the dashboard on 2026-11-14. A real-device Google account handoff still needs a final live check; CI and SDK tests do not impersonate a Google account. Neither sign-in nor profile details opt a user into Firebase Analytics.

## Authentication email delivery

Password sign-in does not send an email. **Email me a sign-in code** explicitly requests a code for an existing account; it sets `createUser = false` so registration and its terms step cannot be bypassed. New accounts must verify their email; the app accepts a code and can resend the signup confirmation. An `email_not_confirmed` password sign-in failure opens that verification screen. Resending preserves the challenge purpose: existing-account sign-in requests another login code, while registration resends the signup confirmation.

Both email templates must include `{{ .Token }}`. In [Authentication → Email Templates](https://supabase.com/dashboard/project/eeyfhmlyopuobtgdfbql/auth/templates), paste [confirmation.html](../supabase/templates/confirmation.html) into **Confirm signup**, with subject **Verify your Loom email**, and [sign_in.html](../supabase/templates/sign_in.html) into **Magic Link**, with subject **Your Loom sign-in code**. The repository config enables the same templates and confirmations for local development. Codes are entered in the app, so these flows do not depend on an email link returning through a website or native deep link.

The 2026-11-14 investigation found `invalid_credentials` sign-ins and `user_repeated_signup` requests for already confirmed accounts. Supabase deliberately accepts repeated signup requests without sending a fresh confirmation or revealing that an account exists. Use password sign-in or the explicit sign-in-code action for an existing account.

Configure a production sender under [Authentication → SMTP Settings](https://supabase.com/dashboard/project/eeyfhmlyopuobtgdfbql/auth/smtp). Supabase’s built-in sender only delivers to organization team addresses and currently permits two messages per hour; it does not provide production delivery guarantees. Use a verified sending domain with an SMTP provider, and keep its credentials only in Supabase. Never put them in the app, GitHub client configuration, or chat. Follow the provider’s domain verification instructions and turn off link tracking for auth email.

Check [Auth logs](https://supabase.com/dashboard/project/eeyfhmlyopuobtgdfbql/logs/auth-logs) for `email_address_not_authorized`, rate-limit or delivery failures. A successful API request confirms acceptance, not inbox delivery; verify delivery with a real address and the provider’s delivery log after configuring SMTP. The app keeps these SDK codes in data, mapping them to typed domain failures and localized messages.

These hosted Auth settings are separate from SQL migrations. The connected Supabase tools currently expose database/log operations but not Auth configuration; no hosted template or SMTP change is implied by editing `config.toml`.

## Session recovery

Supabase Auth loads and saves the encrypted session, including its absolute expiry and rotated
refresh token. The SDK remains the only owner of automatic refresh. Its Android background callback
temporarily publishes `Initializing`; that is not a sign-out. Authenticated reads and user-identity
lookups wait through initialization/refresh instead of issuing anonymous requests. Fallible streams
resolve identity inside their cold flow so a screen opened during resume cannot throw before its
typed error handler is attached.

An open session also attempts a silent, debounced repair on resume; pause/identity changes cancel that foreground request without resetting household state. An interrupted startup exposes Try again after 15 seconds (or a refresh failure). Recovery restarts
the SDK from secure storage only when its refresh job is stopped; it waits for an existing job
instead of racing refresh-token rotation. Offline failures retain credentials and household state.
A rejected/revoked refresh token still clears the SDK session and returns to login. This does not
add offline data support. See the session regressions and final audit for validation limits.

## Android push

1. Register the Android application **`com.eyther.lumbridge`** in your Firebase project.
2. Place its `google-services.json` in `androidApp/`. The file is gitignored; the Google Services plugin is enabled when it exists.
   CI reads the same JSON from the encrypted repository Actions secret `GOOGLE_SERVICES_JSON`.
3. Store `FCM_PROJECT_ID`, `FCM_CLIENT_EMAIL`, and `FCM_PRIVATE_KEY` as Supabase Edge Function secrets.
4. Enable notifications in Loom on a physical device. Android 13+ asks for notification permission.

Firebase is used for Android push transport. Household data, authorization, and scheduling stay in Supabase.

## iOS push

1. Set your Apple signing team in Xcode and enable Push Notifications for **`com.eyther.lumbridge`**.
2. Store `APNS_TEAM_ID`, `APNS_KEY_ID`, and `APNS_PRIVATE_KEY` as Edge Function secrets.
3. Set `APNS_BUNDLE_ID=com.eyther.lumbridge` and choose `APNS_ENVIRONMENT=sandbox` for development-signed builds or `production` for distribution builds.
4. Enable notifications in Loom on a physical device. Its AppDelegate passes the APNs token into the shared registration flow.

Provider credentials are entered through Supabase secrets settings or a gitignored secrets file; do not send them in chat or commit them. See `supabase/functions/.env.example` for the complete variable list.

## RSS publishers

The default allowlist includes BBC, The Guardian, Hacker News, Ars Technica, FeedBurner, NASA, and Expresso feed hosts. Add another trusted publisher by setting `RSS_ALLOWED_HOSTS` to the complete comma-separated list. Expresso is also included when an older configured list omits it; other configured restrictions are preserved. Redirect destinations also need to be listed. Article HTML is reduced to plain text before storage and display.

## Operations

- Monitor `cron.job_run_details`, Edge Function logs, and notification delivery state for failures.
- Authenticated database and HTTP operations require a connection; the dedicated preview holds its sample households in memory.
- Supabase Auth’s leaked-password protection is currently a project setting to enable in the [password security configuration](https://supabase.com/docs/guides/auth/password-security#password-strength-and-leaked-password-protection). The app requires at least 12 characters at registration.
- Security advisor INFO messages about archived prototype tables do not describe the active app schema. New unused-index notices are expected before the app has traffic.

## Shopping and recurring schedules

`shopping_lists_and_recurring_controls` creates per-household lists, backfills existing items into Groceries, and creates a default list for new households. Shopping writes use membership-checked RPCs and server-owned versions so stale edits/undo cannot overwrite an intervening change. Batch insertion is transactional and retry-safe. Archived lists keep their items; at least one list must remain active.

Recurring schedules are readable by household members and manageable by their payer, creator, or the household owner. Pause/cancel stop future entries, resuming schedules the next future monthly occurrence, and cancellation retains expense history. `save_expense_and_set_repeat` saves an edit of an expense and starts, pauses or resumes its bill with it, or does neither; a new bill starts after today. The expense follows the rule for editing expenses, and its bill the one for schedules, which `account_expenses_with_shares` answers as `manages_bill`. Recorded-payment dates use the household timezone and cannot be in the future. Schedule changes increment a version only when values change, preserving compatibility with the minute worker.

## Spending this month

`public.account_month_spending` is a security-invoker view: each person's share of an account's
expenses per calendar month. Row access follows `expenses`, so it shows nothing a member could not
already read.

## Tasks and existing reminder clients

Apply the household-tasks migration before distributing a build with the Tasks tab. The migration
renames the existing table to `public.tasks`, retaining its row policies, scope trigger and
grants. A later migration stopped publishing tables for realtime. Existing records keep notifications
enabled. New tasks may omit a date, and Loom explicitly disables notifications by default. A notification or repeat requires a date.

`public.reminders` remains a security-invoker compatibility view restricted to dated, notifying
tasks. Existing mobile clients and push queue workers continue to use that view; without
realtime they fall back to their existing polling path. `complete_reminder` delegates to the new
locked/expected-date `complete_task` RPC. Keep both compatibility endpoints until old builds are
retired. The local SQL suite tests old/new completion, membership isolation, daylight saving and
notification queue cancellation using disposable fixtures, never hosted household records.

`20261222230000_monthly_and_yearly_tasks.sql` adds `repeat_months` (1 or 12) and `repeat_day` to
tasks. Apply it before distributing a build that offers monthly chores. Older builds fail on a
recurrence they do not know, so those chores keep `recurrence = 'weekly'` for them; completing one
from any build still moves it by its real interval.

`set_task_completed` completes or reopens a task and answers whether it applied. False means the
date sent is no longer the task's: somebody moved it, or completed that occurrence of a repeating
task. The person who completed it gets true when they ask again after a lost answer. Completing a
one-off task does not change its date, so ticking one that somebody else already ticked also answers
true. `complete_task` does the same without an answer, for builds up to 4.0.35. Reopening a task
takes back its latest completion.

Completing a repeating task moves it to the first of its own dates after both the one it had and today
in the household's time zone, whichever function is called. Done early or on its day it moves one step;
missed several times it catches up at once, with one completion recorded and the turn passed once. The
weekday, the day of the month (the 31st, 29 February) and the time on the household's clock stay, except
that a time the clocks skip in spring moves an hour later and stays there. The
skipped dates are never due, so no reminder goes out for them. A repeating task is never left completed,
so there is nothing to reopen and its date does not go back. `loom_private.next_task_due` works the date
out, `TaskDomain.nextDue` gives the same answer in the app (but for a time that comes twice in autumn, where
the server takes the later one), and both are tested with the rows in
`supabase/tests/task_catch_up.sql`.

## Writing at the same time

Two writes that lock the same rows in a different order can each wait for the other. These functions
lock the household first, and then their own rows:

- Shopping: saving and deleting lists, saving items and groups, `insert_shopping_item_after`,
  `reorder_shopping_items` and `remove_completed_shopping_items`.
- Money: `save_expense_account`, `save_expense_account_with_icon`, `save_account_expense`,
  `save_expense_and_set_repeat`, `record_account_settlement`, `save_account_settlement`, `save_account_guest`, `remove_account_guest`,
  and saving, pausing, resuming, cancelling and deleting a recurring bill. The worker does the same for
  a household with a bill due.
- The household: its picture, members, invitations and deletion.

These do not lock the household themselves, and start with their own rows: `delete_expense_account`,
`delete_account_expense`, `delete_account_settlement`, `save_expense_receipt`, `set_expense_account_icon`,
`set_task_completed`, `complete_reminder`, and those of savings, wishlists, dinners, house notes and feeds.
Lock the household first in a new function that changes several kinds of rows, and never lock it after
an account, bill, list or item.

An edit sent again after a lost answer succeeds for expense accounts, expenses, recurring bills and
savings goals when the stored version is the next one and nothing else differs. Payments, guests,
shopping lists and items accept one that is already as asked, whatever its version. Wishes, gift ideas,
house notes and meals do not: there the person is told that it changed. `save_expense_account_with_icon`
refuses a repeated save whose icon is not the stored one.

`save_expense_account_with_icon` saves an account's name and icon together; `save_expense_account`
and `set_expense_account_icon` stay for builds up to 4.0.35.

Apply `20261225090000_audit_fixes.sql` before deploying `refresh-feed` and before distributing a
build newer than 4.0.35, which completes chores and saves accounts through the new functions.

Apply `20261227120000_expense_repeat_edit.sql` before distributing a build newer than 4.0.39, which
changes the repeating of an expense through `save_expense_and_set_repeat`.

## Shopping groups and receipts

`reorder_shopping_items` takes the order a client shows and swaps the positions those rows already
hold. It never changes versions or groups, ignores rows it cannot find, and leaves rows the client
did not list where they are.

`shopping_items.parent_id` supports one same-household/list nesting level. The group RPC freezes all
affected versions before applying parent/child changes; legacy single-item writes are reconciled by
triggers. Bulk completed removal returns the current list rows, including children promoted by parent
deletion, so clients adopt the trigger-generated versions immediately.

Receipt metadata is owned by expenses. `expense_receipts` keeps a versioned private object link (or
a tombstone after removal). `save_expense_receipt` accepts the original expected version and a
validated household/account/expense/photo UUID path. The `expense-receipts` bucket is private, accepts
JPEG only and limits each object to 5 MiB. Current members with expense access can read; the expense
creator, payer or household owner can manage where account access permits. No public URLs or service
credentials are included in the app. Uploads use unique immutable paths without upsert.

The existing authenticated `household-worker` also drains a server-only cleanup queue through the
Storage API. Replaced/deleted photos are queued immediately; unattached uploads are collected after
24 hours. Cleanup leases and link commits coordinate in short database transactions; the lock does
not cover network I/O. Failed deletions remain retryable. Preserve the existing worker authentication
and schedule when deploying this update. Storage metadata deletion alone does not remove a blob.

## Administrators and system monitoring

`loom_private.app_admins` lists the accounts that can open the admin screen. No API role can read or
change it, and it starts empty. Add someone from the Supabase SQL editor, with the email they sign in
with; never put that email in this repository:

```sql
insert into loom_private.app_admins(user_id)
select id from auth.users where email = '<their sign-in email>';
```

The screen opens from You, as Loom admin, once the account is on the list. Remove access by deleting the row. `is_app_admin` only decides whether the app shows the screen.
`admin_statistics` and `admin_health` check the list themselves and return totals only: no names,
identifiers or household content. Keep it that way when adding a number.

Both scheduled functions call `record_job_run` when they finish, so a job that stops is visible.
The feed job also refreshes `website_milestones`, which the website build reads without signing in.
It holds rounded-down totals and stays empty below ten households. Deploy both functions together
with the `admin_statistics_and_milestones` migration.

## Account guests and household features

Trip and event accounts can hold guests (`expense_account_guests`): named people without a Loom
account who can pay, share and settle inside that one account. Participants on expenses, shares,
settlements and recurring rules are checked against `loom_private.account_participants` (account
members plus that account's guests) by the save functions and by deferred constraint triggers,
which replaced the household-member foreign keys. `save_account_guest` and `remove_account_guest`
are the only writes; removal is refused while the guest's balance is not zero and pauses recurring
rules that include them. See [docs/plans/account-guests.md](plans/account-guests.md).

`household_features(household_id, feature, enabled)` switches features off per household; no row
means on. The server reads it with `loom_private.feature_enabled`, the client through
`FeatureGate`. `account_guests` is the first feature: off blocks new guests only.

## Profile pictures

People who share an active household see each other's picture. A household somebody left keeps their
name, and `can_read_picture` and `household_member_history` no longer give it their picture. The
privacy policy says so: apply `former_member_pictures` before publishing it.

## Payment details

`payment_handles` holds how each person likes to be paid back, their favourite first: up to twenty
`options`, each a phone number for MB Way, an IBAN, a Revolut or PayPal username or free text, with a
name when they gave it one. Its policies let only the owner write the row and only people who
currently share a household with them read it. `loom_private.is_payment_option_list` checks the whole
list, and `loom_private.is_iban` an IBAN's shape and check digits.

Apps from before the list read and write one column for each kind. The `payment_options_sync`
trigger keeps those columns equal to the first of each kind, and turns what such an app writes into a
change of that first one, so the others and the free text survive. Only an app that empties all four
deletes the row, and the list with it. Apply the `payment_options` migration before distributing a
build with the list, which can neither read nor save without the column.

## Dinner, savings, wishlists and notes

House notes (`house_notes`), savings (`savings_goals`, `savings_entries`, `savings_schedules`) and
dinners (`dinner_meals`, `dinner_days`) are readable by the household and written only through their
functions. `starter_meals` holds the meals every home starts with, once per language and readable by
anyone signed in; new ones come in a migration. Apply it before distributing a build with Dinner,
which cannot open without that table. A row in `dinner_meals` exists once somebody adds or changes a
meal.

Nobody can read the wishlist tables directly. `household_wishlists` is the only way in: it leaves out
who took an owner's wish, and that anyone did, until the givers choose to show it after the birthday.
Anything new that touches `wish_claims` must keep that true for errors, notifications and activity as
well.

`game_scores` holds one number for each household, person and game, their best there, readable by
the household. It is written through `save_game_score`, which never lowers it. Nothing else about
playing is stored. Apply it before distributing a build with high scores. A game that starts a new
score needs its name in the check first: apply `20261228120000_cat_levels.sql` before a build with
the levels of The Cat Did It.

`household_activity` gathers What's new from records the household can already read, and never from
wishlists. The household worker also books monthly savings and sends savings and birthday reminders,
which open the app with the routes `savings` and `wishlists`.
