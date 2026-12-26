# UI and stability

Adapted from Plannot `ai/PATTERNS_UI.md` and `PATTERNS_VISUAL.md`.

Use Material theme colours, shapes and typography consistently. Keep compact grouped information,
a clear primary action and relevant amounts ahead of metadata. Feature dimensions stay in features;
shared tokens carry shared semantics. Test light/dark, narrow screens, IME and larger text.

Shimmer is for content loading; CircularProgressIndicator is for requests triggered by actions.
Use Loom's draw-phase shimmer for initial loading and explicit refresh with one 300 ms minimum
transition. Match final grouping and retain loaded data/drafts underneath. Resume/background updates
remain immediate and silent. Retain data on refresh failure.

Prefer persistent UI lists/maps/sets and stable keys. Mark sealed UI interfaces and subtypes @Stable;
never annotate mutable types as immutable. Filtering/mapping belongs outside composition. Small
resource resolution stays in composition so language changes update copy immediately.

`config/compose-stability.conf` tells Compose which types from other libraries never change, such as
dates, and that read-only collections are compared by what they hold. `-PloomComposeReports=true` on any compile writes what Compose can skip, and what it calls
unstable, to `build/compose-reports`. Look there before restructuring a screen for speed. Nothing
may ask for frames once a page is still: animate while loading or while something happens only.
Games follow [their own rules](../docs/games/shared-kit.md#battery) for decoration.

Read what changes with every letter or frame (typed text, an animation, the keyboard's height) where
it shows: in the one row, in layout or in drawing. Read by a whole list, it composes every row again.
`RecompositionUiTest` counts this for typing, ticking and the calendar's arrow; the keyboard needs a
phone.

Checkbox/composer/pending rows reserve identical leading and text geometry. Keep one composer
node across commits; writes are serial in entry order. Insets and focus are behavior, not decoration.

App actions use filled, tonal or outlined buttons; navigation uses grouped rows. Avoid TextButton.
Delete uses a filled/outlined destructive button with accessible text and loading.
The action menu can open a confirmation. Success uses transient nonmodal feedback; errors stay actionable.
