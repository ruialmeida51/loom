# ViewModels

Adapted from Plannot `ai/PATTERNS_VIEWMODEL.md`; see [boundaries](PATTERNS_BOUNDARIES.md).
Reference style: authentication/presentation/viewmodel/LoginScreenViewModel.kt and its contract.

- Form: private InnerInputState + inputState; observeWith/updateState expose rendering values.
- A long form keeps its draft when the system closes the app: hand the ViewModel's `SavedStateHandle` and a
  `@Serializable` InnerInputState to core's `SavedDraft`. One-line fields (a shopping item, a nickname, a search) keep
  none. Passwords, sign-in fields and codes never go in saved state, nor do photos or bytes: hold an id and say what
  has to be added again.
  - Take a new record's id from `newRecordId()`, so every try and every return is about the same record.
  - A page calls `openOnce` when its data is there: null means the form is open already, so leave the input alone.
    When `mayBeOnServer`, look a new record up first, as an earlier save may have arrived.
  - Call `markSaving` with the input as the server will have it, then `markSaved`. `OpenedDraft.isSaved` means that the
    save did arrive: leave the form. Show `notice` with core's `DraftNotice`.
  - Name the fields that only mean something together (amount, currency and split) in `linkedFields`,
    and those a new record only follows, such as everybody in the split, in `followingFields`.
  - A form in a sheet has null as `currentInput` while closed. Once its page's records are there, the ViewModel asks
    `takeWaitingRecord()` and opens the form on that record; one that is gone leaves just the page.
- Read destination: launchWith for initial one-shot reads; observeWith for subscriptions. No UI startup effects.
- Host shared state: owned by the Host's store, not a second instance created by a child Screen.
- Use on… events, explicit types, named arguments and multiline calls grouped by intent.
- MutableStateFlow.update lambdas name oldState; fold external results into oldState, never stale captures.
- A failed action maps its AppError through a feature mapper. Never replace all failures with a generic flag.
- Keep initial loading, explicit refreshing and per-action progress separate. Retain loaded data on failure.
- Use delayAtLeast/delayFirstAtLeast once for an intentional initial load or explicit refresh (300 ms). Disable the minimum on lifecycle resubscription and never delay later emissions, such as reloads after the app's own writes.
- Refresh restarts the actual read, preserves drafts/selections and settles on success or typed failure.
- Async success feedback is TextResource? plus a VM-owned cancellable timer (DEFAULT_ALERT_DURATION).
- Use immutable presentation collections; stable keys reflect record identity, never row indexes.
- Streams must not replace pending writes with stale results. Financial/bulk writes retain server concurrency checks.
