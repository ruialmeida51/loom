# Loom engineering conventions

Loom focuses on household management for roommates and couples. Follow the delivery priorities in `docs/product-roadmap.md`; offline functionality is deferred.

Follow the Plannot-derived architecture described in `docs/architecture.md` and the screen and interaction language in `docs/design-language.md`.

- Use the [Loom patterns skill](.agents/skills/loom-patterns/SKILL.md) when implementing or reviewing UI. The guides in `ai/` adapt Plannot's patterns; finish with [the audit](ai/SKILLS_AUDIT.md) of the final diff after fixes and validation.
- Use filled primary, tonal/outlined secondary buttons and grouped navigation rows; avoid text buttons for app actions. The two text-styled exceptions are SectionTitle's header link (such as All tasks) and the snackbar's Undo action, both with 44dp targets. Destructive actions use a filled or outlined destructive button (with loading support), never a text button. A menu may open the confirmation, whose confirm control follows this rule.
- All labelled action buttons delegate to core's DefaultLoomButton through LoomButton, LoomSecondaryButton or DestructiveButton. Follow Plannot's pill shape, shared minimum touch height and label-preserving loading state; do not add feature-owned Material Button/OutlinedButton variants. Selection chips, navigation rows, icon controls and FABs retain their own semantics.
- Brief date/time and confirmation dialogs use DialogActions with two equally weighted controls. This is the explicit exception to vertically stacked full-width form-sheet footers.
- Use the custom SuccessSnackbar for plain success and optional Undo actions. It is a compact pill sized to its message (2.5 s plain, 5 s with Undo) that the user can swipe away. Its lifetime belongs to the feature ViewModel; Undo expires and clears its target, and stale requests must not replace newer feedback. Do not introduce a stock Material snackbar host alongside custom feedback.
- Keep contextual action labels concise: use Delete when the dialog already names the target; put names, scope and consequences in the title/body. Use short verbs such as Revoke and Discard in context, and distinguish destructive Cancel from dismissal with Keep. Accessibility labels on standalone icons still identify the target.
- Confirm sign out and destructive shared actions before writing. Keep the target and typed error available for retry; block duplicate confirmation and dismissal while busy. Routine completion and reversible archive/restore stay direct.
- Use the shared sheet footer: full-width actions stacked vertically, primary Save above outlined Cancel; forms say Save, read-only views say Close. Immediate-selection managers do not need Cancel/Done. Anchor popup menus to the actual caret or overflow control, not the full-width row.
- Lists of records (shopping items, tasks, ledger entries) join into one card with `Modifier.cardSegment`, using core's round `CheckCircle` for checklists; pick among peers (shopping lists, Money accounts, feed filters) with core's `PillChip`, letting scrolling pill rows bleed to the screen edges; switch views of the same content with `SegmentedTabs`. Show each household member with `MemberAvatar` so their colour stays stable.
- Icon backgrounds are core's squircle `IconTile`; never circles or ad-hoc rounded squares. Profile and household photos go through core's `PictureStorage` (upload a fresh path, then link it with the owning feature's `set_*_picture` function, which queues the previous file so only one is stored) and render with `RemotePicture`/`MemberAvatar`/`HouseholdBadge`, falling back to initials.
- Follow Privacy & Legal's compact icon-led grouped rows for settings, account actions and management/selection lists. Show current selection or status inline and put secondary actions in an overflow menu. Keep form fields as inputs; rows do not replace every control.
- Data destinations use the shared pull-to-refresh container. First loads and explicit pull-to-refresh use matching skeletons with one approximately 300 ms minimum transition, as requested by the user. Preserve loaded data beneath this temporary presentation. There are no live server updates or polling (free-tier Supabase): data loads when a screen opens, on pull-to-refresh, and silently after this app's own writes via `SupabaseAccess.write`, with no minimum delay. Wrap every server write in `access.write`. Keep drafts, scroll, focus and selections across refresh and lifecycle events. Forms and static destinations do not have a cosmetic refresh gesture.
- Successful mutations need visible feedback appropriate to the action. Task completion, including a recurring occurrence, shows action progress and a transient success snackbar. Never use skeletons for writes.

- Expenses and payments share full-screen details and create/edit flows, with Edit/Delete in the details toolbar. Focused date/split pickers stay in sheets. Keep each form draft in its own feature ViewModel, separate from the overview.
- Keep sheet controllers and registrations in entrypoint Hosts, their typed navigation models in separate navigation/model/sheet files, and pure form content in the owning feature presentation package. Core owns only generic sheet/layout infrastructure. Use grouped rows for related content and dialogs only for brief confirmations.

- One Gradle module per feature; domain/data/presentation are Kotlin packages.
- Keep the Host → Screen → ViewModel contract/implementation → UseCase → DataSource boundary.
- Domain imports neither data nor presentation; serialized transport models belong in data.
- Feature models and policies live in their owning feature domain, even when several features use them. Depend on that feature directly; do not move them into core for convenience or add core aliases.
- Core contains only reusable infrastructure and generic utilities. Keep sample data in its feature's data package, preferences and device registration in settings, exports in insights, and app routes in entrypoint.
- Feature dependencies are allowed and must remain acyclic. Declare direct dependencies when importing another feature's types.
- Keep demo fixtures and port implementations in `entrypoint/app/demo`; production screens, domain models, and Common DataSources must not branch on a demo mode.
- Put UI copy, plurals, accessibility labels, and validation text in owning-module string resources. Keep resource classes out of domain. Presentation maps typed AppError subclasses to TextResource; Compose resolves the resource.
- Failures cross data/domain boundaries as `AppResult.Failure(error: AppError)`. Feature error families belong in their own `domain/errors`; core owns only generic infrastructure errors. Keep SQLSTATE, HTTP, SDK code and raw-message checks inside data adapters. Never inspect exception text or string error codes in domain or presentation.
- Put each request/response model in its own matching file under `data/network/model/request` or `response`, with `@SerialName` on every wire field. Keep pure `ResponseToDomain` and `DomainToRequest` mappers separate from models and Common DataSources.
- Use `stream()` (or `streamExpenses()` when a port has multiple streams) and `Get…StreamUseCase`. Fallible streams return `Flow<AppResult<T>>`; cached session/settings streams return domain state. Keep Plannot's `observeWith` lifecycle helper name.
- Use descriptive action and dependency names, explicit API return types, named arguments for multi-parameter domain/DTO/DI calls, and explicit imports. ViewModel events use `on…` names; state update lambdas name the previous state `oldState`.
- Open every ViewModel event with `logManager.debug(TAG, "📝 onName()")` and take `LogManager` through the constructor. Log ids and switches only, never typed text or personal data; see [ai/PATTERNS_STYLE.md](ai/PATTERNS_STYLE.md).
- Give observable state, contract APIs, navigation models and reusable components focused files and packages. Keep reducers pure and use `updateState` within `observeWith`.
- Use named Gradle project references such as `projects.shared.features.household`.
- Keep all DI providers and graph assembly in the dedicated `shared/di` Gradle module. Follow Plannot's annotated provider pattern: `@Module`, `@Single` returning domain ports, and `@KoinViewModel(binds = [Contract::class])` returning contracts. Feature classes remain free of DI registration. Use Koin's compiler plugin for Kotlin 2.4; do not add KSP or manual `single`/`viewModel` registrations in features or entrypoint. Preview implementations stay in the dedicated demo package and are supplied through the central port-binding module.
- Write code the way [ai/PATTERNS_STYLE.md](ai/PATTERNS_STYLE.md) describes. `./gradlew detekt` enforces the rules it marks, using Loom's own rule set in `tools/detekt-rules` and `config/detekt/detekt.yml`; there is no baseline and no `@Suppress` of a house rule, so fix the code or change the rule. A new or changed rule needs a case in `HouseRulesTest` (`./gradlew :tools:detekt-rules:test`).
- Run `./gradlew detekt` and `python3 tools/audit_project.py` before committing changes.
- Audit a finished change with [ai/SKILLS_AUDIT.md](ai/SKILLS_AUDIT.md): patterns, correctness and readability finders, then a pragmatic ruling. Fix what survives and audit the final diff again.
- Shared modules apply the `loom.kmp.targets` convention plugin (`buildsystem/convention`), which declares the Android, JVM and iOS targets and derives the namespace from the Gradle path. Add only what a module needs beyond that.
- Games live in `shared/games`: `common` holds what they share, `hub` the Games page, and each game has a module of its own that depends only on `common` and core. Only the hub knows every game, and a game keeps its own Host and destinations. Nothing in a game pressures anyone: no countdowns, refilling lives or near-miss tricks.
- Do not add Repository classes or inner layer/composables Gradle modules.
- Keep form inputs private and mirror them through `observeWith`; state reducers must be pure.
- Screens collect state; InnerScreens receive individual values and callbacks. Hosts own navigation and shared ViewModels.
- Keep money in integer minor units. Validate all money writes transactionally on the server.
- Scope reads and writes by current household membership. Do not expose server keys or private schemas.
- Preserve coroutine cancellation and let DataSources own I/O dispatch.
- Run relevant domain, database, UI, and platform build checks before committing. An iOS build requires macOS/Xcode.
- Changes to a deployed backend need a new migration. Never rewrite an applied migration’s behaviour.

Useful checks are listed in `README.md`. `tools/test_database.py` uses a disposable local database and never connects to the hosted project.

When preparing releases or changing release automation, use the [Loom release skill](.agents/skills/loom-release/SKILL.md). Keep user-facing changes in CHANGELOG.md; the workflow assigns the version and archives notes after a successful upload.
