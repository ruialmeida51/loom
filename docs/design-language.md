# Loom screen and interaction language

Loom helps roommates and couples run a home. Follow Material 3 for the shared visual language,
Tricount for contextual expense splitting, Keep for continuous checklist entry and Todoist for
progressive disclosure during capture. The [research](research/usability-and-design-system.md)
records the comparisons and [redesign brief](plans/redesign-research-brief.md) records the scope.

## Foundations

- Use a complete semantic Material color scheme in light and dark. Loom adapts the original
  Lumbridge warm palette; use surface-container roles for grouped content rather than ad hoc fills.
- The soft colours come from `LoomTone`: a container and the ink that reads on it, in both themes.
  One lead card or icon per block takes a tone; ordinary rows stay on the card surface.
- Use bundled Inter for body/controls and Space Grotesk for headings, following Plannot. The shared
  scale uses 20sp sheet titles, 16sp item titles, 14–15sp body copy and 12sp metadata; headings are
  22–28sp. Money uses tabular numerals. Text scales and wraps; never give copy a fixed height.
  Bundled fonts retain their OFL notices under core composeResources/files/font-licenses.
- Use the named 4/8/12/16/24/32dp spacing scale. Working lists use 16dp phone gutters; related rows
  have compact internal spacing and unrelated sections have 24dp separation where appropriate.
- Shared surfaces use Material shapes, with large shapes for groups/cards and medium shapes for
  nested controls. Open rows use quiet separators; cards represent distinct summaries or articles.
- Preserve at least 48dp touch targets for controls, including visually small checkboxes and
  stepper icons. The text-styled header links and the snackbar's Undo keep 44dp.
  Density comes from hierarchy and grouping, not smaller hit areas.
- Labelled actions use one Plannot-style pill renderer for primary, secondary and destructive
  appearances. Preserve label geometry while showing progress. Brief date/time and confirmation
  dialogs give their two actions equal width; form sheets keep full-width vertically stacked actions.
- Use resource strings/plurals for UI copy, errors, dates and accessibility. Publisher names and
  user content remain data. Keep useful phrases without repeating the page title or instructions.
- Use the Privacy & Legal compact icon-led row pattern for account actions, preferences and
  list/account/feed management. Group related rows with dividers and a selected/status cue. Keep one
  clear row action; overflow menus hold secondary actions. Sign out, Delete account, Leave household
  and Delete household are red rows. Inputs remain inputs rather than being disguised as navigation.
- Debt amounts/status use Material error roles; money owed back uses Loom's semantic green roles in
  light and dark. Keep personal names and textual cues so colour is never the only distinction.

## The same on every page

- **Adding** is the round plus in the bottom right corner (`AddFab` in the refresh container's slot),
  on tabs and on the pages behind them. It is never in the bar, never has words and never becomes a
  full-width button. Lists leave `FloatingActionContentPadding` at their end.
- **Everything else** is behind the dots at the top: Edit first, then what else can be done, Delete
  last. No pencil, bin or share icons in a bar. A sheet that edits something carries the same dots in
  its title row. Money's search and Shopping's favourites are ways in, not actions, and keep their icon.
- **Tapping a row opens it.** Only the circle ticks. Holding a chore selects it, and the sheet it opens
  has Select more for whoever cannot hold.
- **Rows have no dots and do not swipe to delete.** What can be done to a thing is on the page or
  sheet that opens. A row that can only be removed, such as an ingredient, carries a plain remove icon.
- **Forms pick with rows.** A row names what is set and opens a short menu at its caret, with the
  current choice ticked. Pills only switch what a page shows: lists, accounts and feed filters.
- **Spacing**: 16dp gutters and 16dp under the bar; 16dp between blocks, 24dp before a new heading; 8dp
  from a heading to its card; rows 16dp by 12dp with a 40dp icon tile. Form fields sit 16dp apart.
- **One heading**, `GroupHeading`, and **one card**: flat, `surfaceContainerLow`, 24dp corners, whether
  it is a `LoomCard`, a `GroupedSurface` or rows joined by `cardSegment`.

## Navigation and editing

- Home, Shopping, Plan, Money and House are peers, in that order (`HouseholdTab`). Preserve each tab's stack. Peer changes do not play
  push/pop slides. Android Back from a non-Home root returns Home; only Home root exits.
- Home carries household selection. House opens the same chooser from its name; Shopping, Plan and
  Money start with their own heading. The user's picture leads to You from the end of Home's,
  Shopping's, Plan's and Money's heading, and so does their own face or row in House. Selectors use a label-adjacent
  caret and generous touch areas. Child Hosts own Back, title and contextual actions. Global account
  remains outside household scope; sign-out belongs there.
- Forward and backward navigation use one direction policy, including system/predictive Back and
  toolbar Back. The departing destination stays above the returning one with an opaque background.
- The owning Host applies and consumes system/toolbar/bottom-navigation insets once. Scrollable
  forms own their IME clearance. The primary action remains reachable with the keyboard open.
- Use one sheet for a short contextual task: split editing, shopping edits, task creation,
  feed subscription or nickname editing. Fields scroll above a fixed action footer.
  Close or replace a sheet rather than stacking sheets.
- All form sheets stack full-width primary Save above full-width outlined Cancel, with consistent
  spacing. Labels may wrap at larger text sizes; fields scroll above this fixed footer. Read-only sheets say Close; immediate-selection
  managers omit Cancel/Done. Menus anchor to their caret or overflow icon, not the full row.
- Use full destinations for expense and payment capture/details, account creation and browsing full history. Both financial records open details on tap, on a page titled Expense or Payment, and expose the same Edit/Delete toolbar menu; date and split pickers remain focused sheets.
  Dialogs are for brief confirmations. Confirm sign out, destructive shared deletes and invitation
  revocation. Keep retryable failures in context and disable competing dismissal/actions during a write.
  Routine task/checklist completion and reversible archive/restore stay direct.
- Cancel, swipe and Back discard only an unapplied sheet draft; they do not discard the parent form.
  Preserve inputs, focus and scroll on resume, identity refresh and retry.
- Signing in, using a password, the emailed code and household selection/create/join are separate
  destinations. The welcome offers Google, a code by email and a password, in that order, and one
  password form serves both signing in and new accounts. The code has a box per digit and is sent when
  the last one is typed. Its length lives in `VerificationCodeDomain` and must match `otp_length`.
  These pages have no toolbar title: each names itself in its heading. They use `LabelledTextField`,
  with the name above the field; sheets keep the floating label.
  Session initialization/refresh must not temporarily present a signed-out or empty-household flow.

## Data readiness and feedback

- Show matching skeletons during first load and explicit refresh. Sections can become useful
  independently; shopping or optional news must not hold tasks behind a page-wide skeleton.
- Pull-to-refresh briefly shows matching skeletons, with a single approximately 300 ms minimum transition. Retain the existing data, selection, draft and scroll underneath.
  Reloads after the app's own writes remain silent; there are no live or polled updates. A failed refresh keeps prior content and an actionable error.
- Apply Plannot's monotonic helper once for initial/explicit loading only. Resume and background updates never add a timing floor.
- Mutation progress belongs to its button/row, never a page skeleton. Confirm successful recurring
  task completion with a transient snackbar even when the next occurrence remains visible.
- Destructive actions use filled/outlined destructive buttons, including accessible icon buttons,
  with progress and sibling disabling. Menus may open a brief confirmation; never use a text Delete.
- Reference reads may reuse short-lived in-memory snapshots keyed to the current user and scope.
  This is not offline synchronization or financial authorization: writes remain transactional and
  server-validated. Keep cache policy in data and preserve coroutine cancellation.

## Daily workflows

Home informs; it never ticks anything off. It leads with `HomeHero`, the little house under a sky that
follows the clock (`HouseScene`), a low card with a greeting and the date. Below sits what is due
today, late chores first and tonight's dinner last, under a label that counts the chores left, then
Coming up with later chores and bills together (a bill only in its last week). A part with nothing in
it is left out. Then come
two `ToneCard` tiles for Shopping and Money, and News: up to six stories in a row that bleeds to the screen edges, with equal cards and the next
one peeking; a single story takes the whole width. Tapping a block opens its tab, and a bill opens Bills on Money. Adding
stays one tap away: a `ToneIconButton` plus on each tile and the round add FAB. A household with
nothing in it yet gets three first steps instead of empty blocks.
`LoomTone` holds the soft card colours: mint for chores and money, peach for shopping, sky for bills,
butter for favourites. Use them for the blocks that lead a screen and for icon tiles, never for whole lists. `Drawing` holds Loom's own small
pictures, which are decoration and skipped by screen readers. Optional task dates
combine localized relative and absolute dates in the household zone. Empty tasks/shopping use a compact illustrated state without duplicate add actions; errors remain distinct.
Plan is one page: the household's days from the chosen one on. `CalendarStrip` sits on the page without a card, folded on one week; the month's name opens it into the month, with arrows while it is open. A sideways swipe moves by whatever is on show and never changes the chosen day. While it is folded, Today beside the month's name leads back. Today is a ring, the chosen day a disc, and up to three grey dots say how much a day holds. At the other end of that line, where more than one person lives, a menu shows everyone's plan or one person's: their chores, the turns that will be theirs and the dinners they cook. Below come Late, then a heading for every day with something to do or to pay, then Any time. The chosen day always has its heading. A day's dinner and bills are one quiet line each under it, never rows: they open their own page and cannot be ticked. Later turns of a repeating chore show only on the day that was chosen.
A chore allows title-only capture. When, Repeat and Who are three rows of one card, each showing its answer and opening a menu with the usual answers first and a calendar last. The reminder is part of When, and taking turns part of Who once the chore repeats; choosing Any time also removes repeat and notification intent, and choosing a repeat gives the chore a date. A dated task does not imply a notification. Existing reminders retain their schedule and notification behavior. Finished chores sit under Done at the end, the last three until Show all is tapped, and can be reopened. Clear beside the heading deletes all of them for everybody, or only the chosen person's, after a confirmation that counts them. One that somebody reopened meanwhile stays, and the message counts only what was deleted.
Tapping a chore opens its form, whose dots mark it done, select more or delete it; only its circle ticks it. Holding a chore, Select more, or Select chores in Plan's dots starts choosing several: the title becomes the count, the calendar and add button step aside, and a filled Mark done and an outlined Delete sit below the list. Later repeats, dinners and bills fade and cannot be chosen.
Home's add forms are the owning feature's sheets.
Home, Plan and Money have one add FAB outside the skeleton overlay, with matching list clearance. On Home and Plan it is an icon-only `AddFab`; on Money too, where screen readers hear Add expense or Add bill. Like Plannot's it is round, softly coloured frosted glass without a shadow, so what it floats over still shows.
News is manually scrolled, never auto-advances, and does not gate household content.

The full reader offers multi-select source pills (empty selection means All feeds) and Unread.
Read 20 articles per page with an explicit Load more action; append failures retain existing rows
and retry the same cursor. Fetch source/unread filters before pagination. Reading is a stable snapshot
until refresh or returning from News sources, while Home shows the newest six. Its dots lead to News
sources and Refresh. A source opens its address, with Refresh and Remove behind that sheet's dots.
Feed management uses compact publisher and status rows;
pending or failed subscriptions remain visible even without articles.

Money forms start with `MoneyEntryCard`: the amount large in the middle of a soft card, tinted by the
category for an expense, sky for a bill and mint for a payment. Save names the amount. Who paid, the
split and the account share one card; the day, Repeat and, when editing, Receipt are the rows of a second one below
it. The day offers Today, Yesterday and Pick a date. People to include are ticked rows
(`MemberTickRow`), in the split as in an account's form, and an account's currency is a `ChoiceRow`. An
expense that repeats is a bill, so its page says Add bill. While editing, Repeat says what saving does to
the bill, or why it can't change (another currency, somebody else's bill), and a Regular bill row below
it opens that bill's page.
Expense capture shows amount and description first, even while a new form's reference data loads.
Loading/retry never overwrites early typing. Keep payer/date/equal-split defaults and one compact
split summary. A single split sheet
supports equal, weighted shares, exact amounts and percentages with +/- and direct entry. Show
participant results there instead of repeating them on the default form. Existing expense edits
must load the actual record before accepting changes. A failed save retains the complete draft.

Shopping is the working checklist. Enter submits a row and leaves the next draft focused above
IME. Serialize writes in entry order; preserve composer identity and checkbox/text geometry through
pending/acknowledged rows. Failures keep per-row retry/removal. Server-owned positions preserve order.
The dots before each checkbox drag a row, with its grouped items, to a new place; a grouped item
stays inside its group. The new order shows at once and is saved when the row is dropped; the same
moves exist as accessibility actions. Tapping a row edits its name in place, and only then does it
show two buttons: one adds a line below, the other opens the item's sheet. The sheet has the name, the
quantity or note and the category, and its dots hold favourite, Move to a list, the grouping and
Delete; they keep what was typed too. Checked items sit under In the basket with one Clear action, and
tapping one opens its sheet right away. A peach card above the list counts what is left and what is in the basket, and becomes
an All bought picture, with the add row still below it, when nothing is left. Favourites is an
icon beside the title. The dots act on the list on show: Edit, Scan receipt, Share list, Archive or Restore, and
Delete, with Your lists among them; the pills only switch lists. An archived list opened from Your
lists can be read but not written on until it is restored. Confirmed clearing freezes record
versions; concurrent restoration or editing rejects the whole request. List selectors need no Done.

Shopping lists and Money accounts take the order each person likes. Hold a pill and drag it along its
row, or drag a row by its dots in Your lists and All accounts, whose subtitle says the order is only
for this phone. It is kept on the device per person and household and never sent to the server. New
ones go last, archived ones stay below without dots, and "+ New" ends the pills. The order changes
only where things sit: the one that opens by default, and what Home shows, stay the same.

The Money tab reads top to bottom: account pills, one compact mint card, then `SegmentedTabs` for
Expenses and Bills, which stay as they are when another account is chosen. The card holds the
reader's own balance and Settle up; anywhere else on it opens Balances. Share is in the overflow
menu. Settle up lists only the reader's own repayments; Balances shows everyone's, with the month's
spending under the headline. Both are full screens over the same ViewModel. The button on a
repayment records all of it, dated today, with Undo; tapping the person opens the payment form for
part of it or another day. Bills lists what comes back every month: a quiet line with the month's
total and the reader's share, then the next bill first, each with its day in a sky tile. Tapping one
opens its form, whose dots pause, resume or delete it. Paused ones lose the tile, wait below and are left out of the total.
A due bill on Home opens this list, and the floating button adds to whichever list is open. A
reminder is a message the reader sends themselves through the share sheet; Loom never sends one.

The magnifying glass in Money's heading searches the chosen account's whole history on the server,
not only the rows already loaded. An expense matches by its name or who paid, a payment by who was
in it. Accents do not matter, and the word the app uses for the reader finds the reader. Results use
the ledger's own rows and open the same details, and the words typed stay on the way back. A new
search keeps the last matches in view until it answers.

Balances owns separate Everyday/trip/event accounts and who-pays-whom views. Never combine currencies
or debts across accounts. One account sheet combines immediate selection, a separate archived section
and New account. Its rows only choose, archived ones too: Money's own dots edit, archive, reopen or
delete the account on show. It has no Close/Done footer or second manager hop. A trip/event deletion removes its records for everyone and requires its creator or
household owner; Everyday remains the built-in account. Contextual actions expose current balances. History is grouped under the day each record was
added. A row has the title over who paid and the whole price, and at the end what it means for the
reader: "you lent" or "you owe" above that amount, in green or peach, with quiet words and no amount
when it was just for them or not theirs. A payment shows its amount plainly. A row shows its own date
only when it differs from the heading.
Expense details expose Edit, Share, Delete receipt and Delete in their Host toolbar menu, and Balances
and Settle up keep Share in theirs. Prioritize total/title and personal
share, then grouped payer/date/account metadata and named participant shares. An expense allocation
is not an outstanding debt. Confirmations pair outlined Cancel
with a filled destructive action. Repayments use personal wording and named Who paid/Who got it rows.

House opens on `HouseScene`, drawn up to the top edge, with everyone's face over it and what stands
between each of them and you on the everyday account. The household's name opens the chooser; a face
opens that person. Owners also see Invite. Household details is its own page: photo, people, invite,
leaving and deleting. Its rows only open a person; the dots of their profile hold an owner's Make owner
or Make member, and Remove, which closes the profile once it is done. The invitation is one sheet over either page, with the code large in two groups
of three. Making a code shows no snackbar because the code itself is the answer, and Copy confirms on
its own button. Removing someone stays a sheet, not a dialog, because it lists what is still owed.

Under the faces, `HouseTiles` opens what the home keeps together, two by two: each `ToneCard` says how
its feature stands before it is opened, and says what it is for when there is nothing to tell. Add a
tile only for a feature that works. What's new follows, with the last three things people did.
Dinner is one page: a compact card for tonight, the six days after it, what all of them still need
from the shop, and the ways to the meals and to other weeks. The card proposes a meal until one is
planned, and Fill for us never replaces a day somebody planned. Earlier dinners and Plan further
ahead open the same rows seven days at a time, so the days follow each other across a week's end.
Planned days that have passed count as cooked, so nothing needs ticking. A recipe lists its
ingredients; those already on the shopping list say so and are never added twice. Savings only
counts: every page that takes an amount says that no money moves. A goal pins Add money and keeps
Edit, Take out and Delete behind its dots; an entry opens a small sheet that says who, how much and
when, with Delete behind its own dots. A meal's ingredients are dragged by their handle and carry a
plain remove icon, and who loves it is a ticked row per person.
Wishlists keep a secret from the person who wrote the wish. Never show, notify, log or count anything
about claims where the owner could see it, and never let an owner's action answer differently because
of one. Chipping in is settled inside the wish, not in Money, which everyone at home can read.
A wish, a gift idea and a note open by tapping them, with Delete behind the dots of their sheet, where
a part of a present is also taken back. Home shows tonight's dinner among what is
next, and opens it in House.

How to pay you back is a page of its own: each way is a row with its type, the number or username and
an optional name, and dragging one by its dots to the top makes it the favourite. Unlike lists and
accounts, this order is saved for everybody at home, who see the favourite first with a button of its
own and the rest under Other ways.

The feed opens only from Home. You groups how people pay you, how Loom looks on this phone, and
privacy, with sign out and account deletion last. Avoid importing unrelated personal-finance calculators while daily usability is the priority.

## Components, ownership and review

Follow the [component inventory](../ai/PATTERNS_COMPONENTS.md) and [patterns skill](../.agents/skills/loom-patterns/SKILL.md).
Core owns only generic layout, tokens, input, motion and sheet infrastructure. Features own their
forms, rows, prepared display values, errors and business models. Hosts connect typed navigation,
ViewModels and sheets. Preview fixtures/ports stay in `app/demo`.

Use stable item keys and immutable presentation collections. Serialize stream reloads and suppress
equal snapshots; stale responses must not undo acknowledged shopping changes. Shimmer reads its
animation in drawing rather than recomposing its entire skeleton every frame.

Finish with [the audit](../ai/SKILLS_AUDIT.md) after validation and fixes.
Review light/dark, narrow screens, large text, empty/loading/error, real IME, system/toolbar Back,
sheet cancellation and background/resume with a draft. Desktop captures validate shared layout;
Android system bars/IME and iOS gestures require native verification. Keep those limits explicit.

## Shopping groups and receipt photos

Shopping supports a single Keep-style indentation level. Right swipe groups an item beneath the
preceding root; left swipe moves it out. Accessibility actions provide the same commands. Indentation is 24 dp; the root checkbox, pending entry and composer retain identical touch
geometry. Parent completion includes children. Moving a parent moves its children; deleting it
promotes surviving children, and Undo restores the relationship when versions still match.

Receipt capture is optional within the expense form. On a new expense it is the camera in the corner
of the amount card, which then shows the photo; Shopping's dots open the same form with the camera
already up. The phone reads the photo in place of the form, with Cancel, and then fills in the
shop, total, day and Groceries straight away: there is no page to check first. It only goes over
what is empty or what an earlier photo said, never over what was typed. "Ticks off 4 things" opens
what was found on the shopping lists beside what the paper says; a doubtful one is listed unticked
as "Is this it?". Saving ticks them. "Keep the photo" is on unless turned off. Without a total the
form says so and stays usable; when the lists could not be loaded, a row says that and tries again.
Wherever it was opened from, a pill then says what was saved and how much was ticked off.
Editing an expense keeps a Receipt row below the day and Repeat,
whose menu also shows a photo already kept, and reads nothing.
A local preview is kept through retries;
financial writes are not repeated after an attachment failure. Details opens a dedicated photo viewer
with pinch/pan, zoom buttons and Reset. Persistent photo deletion is confirmed; draft discard is direct.
The photo picker is remembered at the Screen root so a system picker does not depend on a sheet's
lifetime. Preparation and upload use action progress, never refresh skeletons.
Details open the photo from the whole receipt row, show a tappable receipt thumbnail and reuse the authenticated download in a bounded,
household-scoped memory cache for the viewer. A thumbnail does not create another stored object.
New uploads are normalized JPEGs capped at 1 MiB, with quality/resolution adjusted before upload;
older receipts up to the previous 5 MiB limit remain readable. The native codec strips source
metadata and normalizes orientation. Supabase stores those optimized bytes.

Shopping exposes each list's favourites in a quick-reuse sheet, including checked-off/removed
starred items. Tapping one adds it, and the cross at its end takes it out of the favourites. Feedback uses the same custom snackbar for plain success and Undo; the feature VM
owns expiry and clears stale targets when the user leaves or starts another action.

## Contextual action copy

Keep contextual action labels concise: use Delete when the dialog already names the target; put
names, scope and consequences in the title/body. Use short verbs such as Revoke and Discard in
context, and distinguish destructive Cancel from dismissal with Keep. Accessibility labels on
standalone icons still identify the target.


## Optional data and notification consent

Use Plannot's independent analytics/crash switches in a startup sheet, off by default. Essential
services are explained separately. A filled Save keeps the
switches as they are; an outlined Allow both sits under it, so accepting is never the easier choice. Dismissing declines new optional categories while preserving any older analytics
choice; persist the answer so resume does not repeat the sheet. What you share, in You, opens the
same chooser.
Notification priming is contextual to creating or viewing a dated notification task, or enabling
notifications in You. Only Allow opens the OS prompt; Not now persists. Denied permissions
lead to system settings, with registration checked on return from that explicit action.

Expense and reimbursement history share compact card geometry. Their rows only open the record, whose
toolbar menu has Edit and Delete. Reimbursements can be corrected or deleted by the original sender, recipient, creator or
household owner. Deletion is confirmed and uses the frozen version; failures retain the target.

Shopping grouping uses one draw offset through drag, acknowledgement and rollback. Never reset the
finger offset before animating the committed indentation. Home skeletons retain grouped cards and
section geometry; initial/manual refresh retain the existing minimum duration.

## Root geometry and recurring management (18 November 2026)

All five roots use core's rootContentPadding: 16 dp top/side gutters,
with RootHeading aligning static titles and selectors to the same 48 dp header geometry
and feature-specific FAB/IME clearance. Root headings use the same title-to-content rhythm;
checklist rows stay compact. Loaded, empty and loading states retain their grouping.

Active and paused recurring bills open a dedicated full-screen editor. Reuse expense capture fields
and focused split/date sheets; Save affects future entries and preserves paused state. The page's dots
pause, resume or delete the bill, and what was typed stays when it is paused or resumed. Deleted/cancelled schedule history remains referenced by
its recorded expenses; a deleted schedule cannot generate new entries.
