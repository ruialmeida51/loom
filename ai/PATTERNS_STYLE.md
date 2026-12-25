# Authored style

How Loom's code reads, as opposed to how it is structured. Adapted from Plannot's
`ai/PATTERNS_STYLE.md`; [boundaries](./PATTERNS_BOUNDARIES.md) and AGENTS.md win on conflict.

Rules marked **detekt** are checked by `./gradlew detekt` (`tools/detekt-rules`, listed in
`config/detekt/detekt.yml`). There is no baseline: a finding fails the build. The rest is for the
author and [the audit](./SKILLS_AUDIT.md).

## Calls and `copy`

- A `copy` inside `update { }` or `updateState { }` puts each field on its own line, even a single
  one. **detekt** Each field ends with a comma.
- The `update { }` parameter is always `oldState`, for input and output state alike. **detekt**
- Two or more arguments to a composable, a constructor or a state take one named argument per line
  once they no longer read as one short call.
- `modifier =` is the first argument of a composable call. **detekt**
- Keep a value on the line of its `=`, for arguments and properties. An expression-bodied function
  may put its body on the next line. **detekt**
- Function-type parameters name what they carry: `onSelect: (accountId: String) -> Unit`. **detekt**
- Lines stay within 100 columns. **detekt**

```kotlin
// ✅
mutableState.update { oldState ->
    oldState.copy(
        accountId = accountId,
    )
}

val error = if (name.isBlank()) {
    TextResource.Resource(Res.string.account_name_required)
} else {
    null
}

// ❌
mutableState.update { it.copy(accountId = accountId) }

val error =
    if (name.isBlank()) TextResource.Resource(Res.string.account_name_required)
    else null
```

A chain that breaks puts every call on its own line:

```kotlin
modifier = Modifier
    .fillMaxWidth()
    .padding(horizontal = LoomSpacing.content)
    .testTag("expense_account"),
```

## Handlers read top to bottom

A handler is named locals, a blank line, then the state update. Work the value out first and name
it; the `update` lambda only assigns.

That lambda re-runs when a write races it, so it never launches, emits or calls a use case.
**detekt**

A blank line separates logical steps. When an outcome has several branches, name each transition as
a private state extension rather than growing the `when` inside `update`.

Launch with `launch { }` from the lifecycle helpers, never `viewModelScope.launch`. **detekt**

## Branches over chains

- No `takeIf` or `takeUnless`. Name the condition, return early, or write the `if`. **detekt**
- No `as?`. Match with `when`/`is`; read a result with `getOrNull()` or `errorOrNull()`. **detekt**
- Two outcomes are an `if`/`else`; three or more are a `when`. Never chain `else if`. **detekt**
- `?.let` is fine for rendering an optional piece of UI. `also` is fine for a side step on a value
  that is then returned or passed on.
- A branch over a sealed type uses `is`, objects included, so adding data to a case later never
  changes how it is matched. Enums match by value.

```kotlin
// ✅
val hasMore = candidates.size > limit

return LedgerPageDomain(
    records = records,
    nextCursor = if (hasMore) records.lastOrNull()?.cursor else null,
)

// ❌
nextCursor = records.lastOrNull()?.cursor?.takeIf { candidates.size > limit },
```

Name a lambda's parameter in anything longer than one short line. `it` is for one-liners.

## Names

- Say what the thing is in full. No abbreviations, no single letters outside a one-line lambda.
- One word per idea. Use the word the UI or backend already uses and don't add a second.
- A name says what it holds: `every`, not `cadenceValue`. `Data`, `Info`, `Value`, `Type`, `Helper`
  and `Manager` don't carry meaning on their own.
- Screen callbacks: `onX` for events, `onXChanged` for inputs.

## Plain over clever

Write the version a reader follows in one pass, even when it does a little more work.

- One rule, one home. Functions that answer the same question share the helper that holds it.
- Keep a speed-up that pays off and say what it saves. Drop one that saves nothing you can name.
- Nothing without a caller in main code. A function kept alive only by its tests goes with them.
- Examples of inputs and outputs go in a test, not in a KDoc.

## Comments

- KDoc belongs on types and functions other code calls. Describe a constructor field with `@param`
  in the class KDoc; a derived value or constant may carry a short `//` line. **detekt**
- No block comment inside a body. **detekt**
- No em dashes. **detekt**
- Say what the code does and any constraint it cannot show. Don't narrate the next line, argue the
  case, or record how the code got here ("previously", "no longer"): that is the commit message.

## Logging

Each ViewModel event opens with its log line, then a blank line, so a console reads as the story of
what someone did. `HandlerOpensWithLog`, `LogEmoji` and `NoTypedTextInLog` check this.

```kotlin
override fun onListSelected(id: String) {
    logManager.debug(TAG, "📝 onListSelected(id($id))")

    if (state.value.busy) return
```

- `📝` for debug, `💥` for errors. No other emoji.
- Name the function, and only the ids, switches and modes it received. Never log what someone typed,
  a name, an email, an amount, a password, a token or a code.
- An error line is a plain sentence and passes the throwable. `SupabaseAccess` logs a
  failed `read`, `write` or `watch`, so a ViewModel does not log the same failure again.
- Installed builds drop debug lines and print only the types of an error, never its message.
- Tests pass `LogManager()`, which has no loggers and stays silent.

## Layers a tool can see

- A Screen takes its ViewModel from its Host's store, never `koinViewModel(viewModelStoreOwner =)`.
  An `Inner…Screen` takes values, not the ViewModel, contract or whole state. **detekt**
- `CircularProgressIndicator` stays in core's components and `ModalBottomSheet` in its bottom sheet
  package; use the loading button, a skeleton or `BottomSheetLayout`. **detekt**
- A composable named `…Host` owns a `Navigator`; one destination is a `…Page`. **detekt**
- `Instant.parse` belongs in a data mapper, inside the DataSource's error handling. **detekt**
- No Repository classes. **detekt**
