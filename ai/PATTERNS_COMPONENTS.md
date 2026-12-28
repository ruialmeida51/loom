# Components

Adapted from Plannot `ai/PATTERNS_COMPONENTS.md`; [design language](../docs/design-language.md).

| Need | Component / ownership |
| --- | --- |
| Primary action | core LoomButton, automatic loading disable |
| Secondary action | core LoomSecondaryButton, matching shape and touch height; LoomTonalButton (soft green) when it is worth taking too, LoomSoftButton (soft grey) for the quieter partner inside a card |
| Destructive action | core DestructiveButton / DestructiveIconButton, or DestructiveConfirmation |
| Data refresh container | core container/PullToRefreshContentContainer |
| Transient success | core snackbar/SuccessSnackbar; lifetime in VM |
| Actionable Undo | core snackbar/SuccessSnackbar optional action; bounded lifetime and target in the feature VM |
| Paged list | core pagination/PaginatedLazyColumn + PaginationUi; never a hand-rolled LazyColumn end check or "Load more" button |
| Lead card in a soft colour | core ToneCard with a LoomTone; colours come from LoomColors.tone |
| Icon button on a soft colour | core ToneIconButton |
| Row divider | core LoomDivider (outlineVariant); never a hand-coloured HorizontalDivider |
| Failed read with retry | core RetryNotice (ErrorNotice + secondary retry, default "Try again") |
| Saving indicator in a row | core ActionProgress in place of the row's control; never for content loading |
| Card surface | core LoomCard (shape, contentPadding, spacing); pass PaddingValues() for edge-to-edge pictures |
| Content skeleton | core LoadingCard for a whole card, LoadingLine/LoadingRow/LoadingRows/LoadingForm for its parts; feed owns its preview skeleton |
| Refresh preserving focus/geometry | core RefreshSkeletonContent; Home scopes it per section |
| Illustrated empty state | core DrawnEmptyState with a LoomDrawing. Feature-owned copy |
| Drawings and the little house | core Drawing, HouseScene and SceneBanner; restingSky when the scene says nothing about the time |
| People | household MemberPickerRow for one person, MemberTickRow for several |
| Calendar | core CalendarStrip with its week and month; date picker dialogs take loomDatePickerColors |
| How much of an amount is there | core AmountBar |
| A quiet line of explanation | core QuietNote; ToneNotice when it needs a soft colour |
| "Alex, Sam and Rita" | core joinedText |
| Amount text | expenses Long.toMoney, then formatted, or formattedShort for large round sums; toAmountInput fills a field |
| On/off setting | core SwitchRow; LoomSwitch alone when the words of the row do something else |
| Labelled input | core LabelledTextField |
| Heading over a group of rows | core GroupHeading, whose action is a HeaderLink; TitledGroup keeps it 8dp from its content |
| Name over one form field | core FieldLabel; LabelledTextField brings its own |
| Pick one of a few in a form | core ChoiceRow; MenuRow when the menu holds more than the choices, such as a date picker |
| One important way in | core ToneNavigationCard |
| Pills in one scrolling line | core PillRow |
| Pick an icon | core IconChoiceGrid |
| Root content layout | core layout/RootHeading (with HeadingAction icons) and rootContentPadding align static titles/selectors and shared gutters |
| Shared section layout | core GroupedSurface, NavigationRow, GroupHeading; Privacy & Legal is the preferred row reference |
| Identity | core MemberAvatar / PersonAvatar; feature owns labels, roles and display models |
| Adding to a page | core AddFab in the refresh container's Scaffold slot; matching FloatingActionContentPadding |
| A page's or sheet's other actions | entrypoint RecordMenu for Edit … Delete, or core ActionMenu with heading; FormBottomSheet's menu slot in a sheet. Never on a row; feature owns permissions, confirmation and feedback |
| Selector | core SelectorButton, label-adjacent caret |
| Forms / sheets | core FormBottomSheet; omit actions for immediate-selection content, feature owns pure content, Host owns controller |
| Brief dialog footer | core DialogActions, equally weighted Cancel and Save/confirm |
| Optional task date | tasks TaskDueDate + TaskDateUi (feature-owned) |
| Checklist, drag to reorder | shopping row components and ShoppingReorderState (feature-owned) |
| Pills or sheet rows in somebody's own order | core components/reorder: rememberReorderState with holdToReorder on a pill or ReorderHandle in a row; DeviceOrderStorage and inSavedOrder keep it on the device. Payment options save theirs on the server, because housemates see it |

A reusable component has no ViewModel, UseCase or route. Transient picker drafts belong to the
component state holder; the committed value/error belongs to the owning feature VM. Core remains generic.

Settings, account actions, source management and list/account selection use compact icon-led rows.
Group related rows with quiet dividers; show selected state or a concise status. A destructive row
uses an explicit destructive title/icon and error colour. The page's or sheet's own dots hold secondary actions,
whose destructive confirmation uses the shared filled destructive control beside outlined Cancel.
Confirm sign out and destructive shared actions; disable dismissal/duplicate writes while busy. Keep
typed failure feedback in context for retry. Routine completion and reversible archive/restore stay direct.

FormBottomSheet uses a fixed vertical footer: full-width primary Save above full-width outlined
Cancel, with shared small spacing. Fields scroll separately. Forms and draft selections say Save; read-only views say Close. Immediate-selection
managers omit Cancel/Done and use an explicit creation action where needed. Localized labels may wrap.
Labelled actions share Plannot's pill shape and at least a 48dp touch target through DefaultLoomButton.
The public primary/secondary/destructive variants delegate their appearance to that one renderer.
Loading preserves the label's measured layout instead of inserting a spinner beside it. Brief date,
time and confirmation dialogs use equally weighted horizontal DialogActions; form-sheet footers
remain vertically stacked. Immediate row-action sheets may omit the footer entirely.

NavigationRow supports glyphTint and trailingContent for an anchored caret/popup or progress.
SelectorButton's menu slot anchors its popup to the caret. Transient expansion stays in the component;
committed selection and errors stay in the feature VM. MemberPickerRow remains household-owned because
it understands members and the current user. PersonAvatar is decorative beside an accessible name;
features choose semantic emphasis.

Keep contextual action labels concise: use Delete when the dialog already names the target; put
names, scope and consequences in the title/body. Use short verbs such as Revoke and Discard in
context, and distinguish destructive Cancel from dismissal with Keep. Accessibility labels on
standalone icons still identify the target.
