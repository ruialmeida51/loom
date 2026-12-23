package com.eyther.lumbridge.features.wishlists.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.eyther.lumbridge.core.coroutines.extensions.delayFirstAtLeast
import com.eyther.lumbridge.core.coroutines.stateflow.observeWith
import com.eyther.lumbridge.core.coroutines.stateflow.updateState
import com.eyther.lumbridge.core.domain.newId
import com.eyther.lumbridge.core.domain.today
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.domain.wrapper.getOrThrow
import com.eyther.lumbridge.core.domain.wrapper.safeCall
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.core.presentation.components.snackbar.DEFAULT_ALERT_DURATION
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.expenses.domain.model.MoneyDomain
import com.eyther.lumbridge.features.expenses.domain.model.toAmountInput
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import com.eyther.lumbridge.features.household.domain.usecase.GetMembersStreamUseCase
import com.eyther.lumbridge.features.wishlists.domain.errors.WishlistsError
import com.eyther.lumbridge.features.wishlists.domain.model.BirthdayReminderDomain
import com.eyther.lumbridge.features.wishlists.domain.model.GiftIdeaDomain
import com.eyther.lumbridge.features.wishlists.domain.model.WishDomain
import com.eyther.lumbridge.features.wishlists.domain.model.WishlistProfileDomain
import com.eyther.lumbridge.features.wishlists.domain.model.WishlistsDomain
import com.eyther.lumbridge.features.wishlists.domain.usecase.ClaimWishUseCase
import com.eyther.lumbridge.features.wishlists.domain.usecase.DeleteGiftIdeaUseCase
import com.eyther.lumbridge.features.wishlists.domain.usecase.DeleteWishUseCase
import com.eyther.lumbridge.features.wishlists.domain.usecase.GetWishlistsStreamUseCase
import com.eyther.lumbridge.features.wishlists.domain.usecase.ReleaseWishUseCase
import com.eyther.lumbridge.features.wishlists.domain.usecase.RemindWishGiversUseCase
import com.eyther.lumbridge.features.wishlists.domain.usecase.RevealWishUseCase
import com.eyther.lumbridge.features.wishlists.domain.usecase.SaveGiftIdeaUseCase
import com.eyther.lumbridge.features.wishlists.domain.usecase.SaveWishUseCase
import com.eyther.lumbridge.features.wishlists.domain.usecase.SaveWishlistProfileUseCase
import com.eyther.lumbridge.features.wishlists.domain.usecase.SetWishBuyerUseCase
import com.eyther.lumbridge.features.wishlists.domain.usecase.SetWishPaidBackUseCase
import com.eyther.lumbridge.features.wishlists.domain.usecase.SetWishReceivedUseCase
import com.eyther.lumbridge.features.wishlists.generated.resources.Res
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_birthday_saved
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_claimed
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_deleted
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_idea_deleted
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_idea_saved
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_part_saved
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_released
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_reminded
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_saved
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_shown
import com.eyther.lumbridge.features.wishlists.presentation.mapper.toWishlistsTextResource
import com.eyther.lumbridge.features.wishlists.presentation.model.WishActionUi
import com.eyther.lumbridge.features.wishlists.presentation.model.WishlistConfirmationUi
import com.eyther.lumbridge.features.wishlists.presentation.model.WishlistSheetUi
import com.eyther.lumbridge.features.wishlists.presentation.viewmodel.contracts.WishlistsScreenViewModelContract
import com.eyther.lumbridge.features.wishlists.presentation.viewmodel.contracts.WishlistsState
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource

private const val TAG = "WishlistsScreenViewModel"

/** Everyone's lists, one opened list or wish, and the ideas share this. */
@OptIn(ExperimentalCoroutinesApi::class)
class WishlistsScreenViewModel(
    private val getWishlistsStreamUseCase: GetWishlistsStreamUseCase,
    private val getMembersStreamUseCase: GetMembersStreamUseCase,
    private val saveWishUseCase: SaveWishUseCase,
    private val setWishReceivedUseCase: SetWishReceivedUseCase,
    private val deleteWishUseCase: DeleteWishUseCase,
    private val claimWishUseCase: ClaimWishUseCase,
    private val releaseWishUseCase: ReleaseWishUseCase,
    private val setWishBuyerUseCase: SetWishBuyerUseCase,
    private val setWishPaidBackUseCase: SetWishPaidBackUseCase,
    private val remindWishGiversUseCase: RemindWishGiversUseCase,
    private val revealWishUseCase: RevealWishUseCase,
    private val saveGiftIdeaUseCase: SaveGiftIdeaUseCase,
    private val deleteGiftIdeaUseCase: DeleteGiftIdeaUseCase,
    private val saveWishlistProfileUseCase: SaveWishlistProfileUseCase,
    private val context: HouseholdContextDomain,
    private val logManager: LogManager,
) : WishlistsScreenViewModelContract() {
    private val sheetInput = MutableStateFlow<WishlistSheetUi?>(null)

    // Keeps its id while it is typed, so trying again never saves the idea twice.
    private val quickIdeaInput = MutableStateFlow<GiftIdeaDomain?>(null)
    private val refreshRequests = MutableStateFlow(0)
    private var feedbackJob: Job? = null
    private val mutableState = MutableStateFlow(
        WishlistsState(
            userId = context.userId,
            currency = context.currency,
            today = today(context.timeZone),
        ),
    )
        .observeWith(viewModelScope) { state ->
            sheetInput.updateState(state) { input ->
                copy(
                    sheet = input,
                )
            }
        }
        .observeWith(viewModelScope) { state ->
            quickIdeaInput.updateState(state) { input ->
                copy(
                    quickIdea = input,
                )
            }
        }
        .observeWith(viewModelScope) { state ->
            refreshRequests
                .flatMapLatest {
                    getWishlistsStreamUseCase()
                        .delayFirstAtLeast(
                            enabled = state.value.loading || state.value.refreshing,
                        )
                }
                .onEach { showToday(state = state) }
                .updateState(state) { result ->
                    when (result) {
                        is AppResult.Success ->
                            copy(
                                lists = result.value,
                                loading = false,
                                loaded = true,
                                refreshing = false,
                                loadError = null,
                            )
                        is AppResult.Failure ->
                            copy(
                                loading = false,
                                refreshing = false,
                                loadError = result.error.toWishlistsTextResource(),
                            )
                    }
                }
        }
        .observeWith(viewModelScope) { state ->
            refreshRequests
                .flatMapLatest { getMembersStreamUseCase(householdId = context.id) }
                .updateState(state) { result ->
                    when (result) {
                        is AppResult.Success ->
                            copy(
                                members = result.value.toImmutableList(),
                            )
                        // Names are extra here; the people themselves are House's to report.
                        is AppResult.Failure -> this
                    }
                }
        }

    override val state = mutableState.asStateFlow()

    override fun onRefresh() {
        logManager.debug(TAG, "📝 onRefresh()")

        if (state.value.refreshing) return
        showToday(state = mutableState)
        mutableState.update { oldState ->
            oldState.copy(
                refreshing = true,
                loadError = null,
                actionError = null,
            )
        }
        refreshRequests.update { oldState -> oldState + 1 }
    }

    override fun onSheet(sheet: WishlistSheetUi) {
        logManager.debug(TAG, "📝 onSheet()")

        openSheet(sheet = sheet)
    }

    override fun onSheetChanged(sheet: WishlistSheetUi) {
        logManager.debug(TAG, "📝 onSheetChanged()")

        if (!state.value.busy) sheetInput.value = sheet.limited()
    }

    override fun onSaveSheet() {
        logManager.debug(TAG, "📝 onSaveSheet()")

        when (val sheet = sheetInput.value) {
            is WishlistSheetUi.Wish ->
                perform(message = Res.string.wish_saved) {
                    saveWishUseCase(
                        wish = sheet.wish.copy(priceMinor = parsePrice(text = sheet.price)),
                    )
                }
            is WishlistSheetUi.Part ->
                perform(message = Res.string.wish_part_saved) {
                    claimWishUseCase(
                        wishId = sheet.wishId,
                        amountMinor = parsePrice(text = sheet.amount)
                            ?: throw WishlistsError.InvalidPrice(),
                    )
                }
            is WishlistSheetUi.Idea ->
                perform(message = Res.string.wish_idea_saved) {
                    saveGiftIdeaUseCase(idea = sheet.idea)
                }
            is WishlistSheetUi.Birthday ->
                saveProfile(message = Res.string.wish_birthday_saved) {
                    it.copy(birthday = sheet.birthday)
                }
            // These save as things are ticked, so there is nothing left to do.
            WishlistSheetUi.Received,
            WishlistSheetUi.Visibility,
            is WishlistSheetUi.SharedIdeas,
            null,
            -> closeSheet()
        }
    }

    override fun onCloseSheet() {
        logManager.debug(TAG, "📝 onCloseSheet()")

        closeSheet()
    }

    override fun onAddWish() {
        logManager.debug(TAG, "📝 onAddWish()")

        openSheet(
            sheet = WishlistSheetUi.Wish(
                wish = WishDomain(id = newId(), ownerId = context.userId, title = ""),
                price = "",
            ),
        )
    }

    override fun onEditWish(wish: WishDomain) {
        logManager.debug(TAG, "📝 onEditWish(wish(${wish.id}))")

        openSheet(
            sheet = WishlistSheetUi.Wish(
                wish = wish,
                price = wish.priceMinor.toAmountInput(currency = context.currency),
            ),
        )
    }

    override fun onReceived(wish: WishDomain, received: Boolean) {
        logManager.debug(TAG, "📝 onReceived(received($received))")

        perform(message = null, closesSheet = false) {
            setWishReceivedUseCase(wishId = wish.id, received = received)
        }
    }

    override fun onTakeWish(wish: WishDomain) {
        logManager.debug(TAG, "📝 onTakeWish()")

        perform(message = Res.string.wish_claimed, action = WishActionUi.TAKE) {
            claimWishUseCase(wishId = wish.id, amountMinor = null)
        }
    }

    override fun onReleaseWish(wish: WishDomain) {
        logManager.debug(TAG, "📝 onReleaseWish()")

        perform(message = Res.string.wish_released, action = WishActionUi.RELEASE) {
            releaseWishUseCase(wishId = wish.id)
        }
    }

    override fun onChipIn(wish: WishDomain) {
        logManager.debug(TAG, "📝 onChipIn()")

        val mine = wish.claimOf(userId = context.userId)?.amountMinor
        openSheet(
            sheet = WishlistSheetUi.Part(
                wishId = wish.id,
                amount = mine.toAmountInput(currency = context.currency),
            ),
        )
    }

    override fun onBuyer(wish: WishDomain, userId: String) {
        logManager.debug(TAG, "📝 onBuyer()")

        perform(message = null) { setWishBuyerUseCase(wishId = wish.id, userId = userId) }
    }

    override fun onPaidBack(wish: WishDomain, paidBack: Boolean) {
        logManager.debug(TAG, "📝 onPaidBack()")

        perform(message = null) { setWishPaidBackUseCase(wishId = wish.id, paidBack = paidBack) }
    }

    override fun onRemindGivers(wish: WishDomain) {
        logManager.debug(TAG, "📝 onRemindGivers()")

        perform(message = Res.string.wish_reminded, action = WishActionUi.REMIND) {
            remindWishGiversUseCase(wishId = wish.id)
        }
    }

    override fun onAddIdea(forUserId: String) {
        logManager.debug(TAG, "📝 onAddIdea()")

        openSheet(sheet = WishlistSheetUi.Idea(idea = newIdea(forUserId = forUserId, title = "")))
    }

    override fun onQuickIdeaChanged(forUserId: String, title: String) {
        logManager.debug(TAG, "📝 onQuickIdeaChanged()")

        if (state.value.busy) return
        val short = title.take(WishDomain.MAX_TITLE_LENGTH)
        quickIdeaInput.update { oldState ->
            if (oldState?.forUserId == forUserId) oldState.copy(title = short)
            else newIdea(forUserId = forUserId, title = short)
        }
    }

    override fun onSaveQuickIdea() {
        logManager.debug(TAG, "📝 onSaveQuickIdea()")

        val idea = quickIdeaInput.value ?: return
        if (idea.title.isBlank()) return
        perform(
            message = Res.string.wish_idea_saved,
            onSaved = { quickIdeaInput.value = null },
        ) {
            saveGiftIdeaUseCase(idea = idea)
        }
    }

    override fun onIdeaShared(idea: GiftIdeaDomain, shared: Boolean) {
        logManager.debug(TAG, "📝 onIdeaShared(shared($shared))")

        val changed = idea.copy(shared = shared)
        perform(
            message = null,
            closesSheet = false,
            // The next tick builds on this one, even before the lists have loaded again.
            onSaved = {
                applyToLists { it.withIdea(idea = changed.copy(version = idea.version + 1)) }
            },
        ) {
            saveGiftIdeaUseCase(idea = changed)
        }
    }

    override fun onReminder(reminder: BirthdayReminderDomain) {
        logManager.debug(TAG, "📝 onReminder(reminder($reminder))")

        saveProfile(message = null) { it.copy(reminder = reminder) }
    }

    override fun onBirthdayRemoved() {
        logManager.debug(TAG, "📝 onBirthdayRemoved()")

        saveProfile(message = null) { it.copy(birthday = null) }
    }

    override fun onVisibleTo(memberId: String, visible: Boolean) {
        logManager.debug(TAG, "📝 onVisibleTo(visible($visible))")

        saveProfile(message = null, closesSheet = false) { profile ->
            profile.copy(
                hiddenFrom = if (visible) profile.hiddenFrom - memberId
                else profile.hiddenFrom + memberId,
            )
        }
    }

    override fun onAsk(confirmation: WishlistConfirmationUi) {
        logManager.debug(TAG, "📝 onAsk()")

        if (state.value.busy) return
        mutableState.update { oldState ->
            oldState.copy(
                asked = confirmation,
                actionError = null,
            )
        }
    }

    override fun onConfirm() {
        logManager.debug(TAG, "📝 onConfirm()")

        when (val asked = state.value.asked) {
            is WishlistConfirmationUi.DeleteWish ->
                perform(message = Res.string.wish_deleted) {
                    deleteWishUseCase(wishId = asked.wish.id)
                }
            is WishlistConfirmationUi.DeleteIdea ->
                perform(message = Res.string.wish_idea_deleted) {
                    deleteGiftIdeaUseCase(ideaId = asked.idea.id)
                }
            is WishlistConfirmationUi.Reveal ->
                perform(message = Res.string.wish_shown) {
                    revealWishUseCase(wishId = asked.wish.id)
                }
            null -> Unit
        }
    }

    override fun onDismissConfirmation() {
        logManager.debug(TAG, "📝 onDismissConfirmation()")

        if (state.value.busy) return
        mutableState.update { oldState ->
            oldState.copy(
                asked = null,
                actionError = null,
            )
        }
    }

    override fun onDismissError() {
        logManager.debug(TAG, "📝 onDismissError()")

        clearActionError()
    }

    override fun onFeedbackDismissed() {
        logManager.debug(TAG, "📝 onFeedbackDismissed()")

        feedbackJob?.cancel()
        clearFeedback()
    }

    /** The page may stay open past midnight. */
    private fun showToday(state: MutableStateFlow<WishlistsState>) {
        val today = today(context.timeZone)
        state.update { oldState ->
            oldState.copy(
                today = today,
            )
        }
    }

    private fun closeSheet() {
        if (state.value.busy) return
        sheetInput.value = null
        clearActionError()
    }

    private fun openSheet(sheet: WishlistSheetUi) {
        if (state.value.busy) return
        clearActionError()
        sheetInput.value = sheet
    }

    private fun saveProfile(
        message: StringResource?,
        closesSheet: Boolean = true,
        change: (profile: WishlistProfileDomain) -> WishlistProfileDomain,
    ) {
        // Before the lists came, the usual settings would replace the real ones.
        if (!state.value.loaded) return
        val profile = change(state.value.myProfile)
        perform(
            message = message,
            closesSheet = closesSheet,
            // The next change builds on this one, even before the lists have loaded again.
            onSaved = { applyToLists { it.withProfile(profile = profile) } },
        ) {
            saveWishlistProfileUseCase(profile = profile)
        }
    }

    private fun applyToLists(change: (lists: WishlistsDomain) -> WishlistsDomain) {
        mutableState.update { oldState ->
            oldState.copy(
                lists = change(oldState.lists),
            )
        }
    }

    /** Runs one write. A failure leaves the sheet or the question open to try again. */
    private fun perform(
        message: StringResource?,
        closesSheet: Boolean = true,
        action: WishActionUi? = null,
        onSaved: () -> Unit = {},
        write: suspend () -> AppResult<Unit>,
    ) {
        if (state.value.busy) return
        mutableState.update { oldState ->
            oldState.copy(
                busy = true,
                acting = action,
                actionError = null,
            )
        }
        launch {
            val result = safeCall { write().getOrThrow() }
            if (result is AppResult.Success) onSaved()
            mutableState.update { oldState ->
                when (result) {
                    is AppResult.Success ->
                        oldState.copy(
                            busy = false,
                            acting = null,
                            asked = null,
                        )
                    is AppResult.Failure ->
                        oldState.copy(
                            busy = false,
                            acting = null,
                            actionError = result.error.toWishlistsTextResource(),
                        )
                }
            }
            if (result is AppResult.Success) {
                if (closesSheet) sheetInput.value = null
                message?.let(::showFeedback)
            }
        }
    }

    /** Null for a price left empty. */
    private fun parsePrice(text: String): Long? {
        if (text.isBlank()) return null
        val price = safeCall { MoneyDomain.parse(text = text, currency = context.currency) }
        return when (price) {
            is AppResult.Success -> price.value.minorUnits
            is AppResult.Failure -> throw WishlistsError.InvalidPrice(cause = price.error)
        }
    }

    private fun newIdea(forUserId: String, title: String): GiftIdeaDomain =
        GiftIdeaDomain(
            id = newId(),
            authorId = context.userId,
            forUserId = forUserId,
            title = title,
        )

    private fun WishlistSheetUi.limited(): WishlistSheetUi =
        when (this) {
            is WishlistSheetUi.Wish ->
                copy(
                    wish = wish.copy(
                        title = wish.title.take(WishDomain.MAX_TITLE_LENGTH),
                        detail = wish.detail.take(WishDomain.MAX_DETAIL_LENGTH),
                        link = wish.link.take(WishDomain.MAX_LINK_LENGTH),
                    ),
                )
            is WishlistSheetUi.Idea ->
                copy(
                    idea = idea.copy(
                        title = idea.title.take(WishDomain.MAX_TITLE_LENGTH),
                        detail = idea.detail.take(WishDomain.MAX_DETAIL_LENGTH),
                    ),
                )
            else -> this
        }

    private fun clearActionError() {
        mutableState.update { oldState ->
            oldState.copy(
                actionError = null,
            )
        }
    }

    private fun showFeedback(message: StringResource) {
        mutableState.update { oldState ->
            oldState.copy(
                feedback = TextResource.Resource(message),
            )
        }
        feedbackJob?.cancel()
        feedbackJob = launch {
            delay(DEFAULT_ALERT_DURATION)
            clearFeedback()
        }
    }

    private fun clearFeedback() {
        mutableState.update { oldState ->
            oldState.copy(
                feedback = null,
            )
        }
    }
}
