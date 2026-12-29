package com.eyther.lumbridge.features.expenses.presentation.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.eyther.lumbridge.core.coroutines.stateflow.launchWith
import com.eyther.lumbridge.core.coroutines.stateflow.observeWith
import com.eyther.lumbridge.core.coroutines.stateflow.updateState
import com.eyther.lumbridge.core.domain.today
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.domain.wrapper.errorOrNull
import com.eyther.lumbridge.core.domain.wrapper.getOrNull
import com.eyther.lumbridge.core.domain.wrapper.getOrThrow
import com.eyther.lumbridge.core.domain.wrapper.safeCall
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.core.viewmodel.OpenedDraft
import com.eyther.lumbridge.core.viewmodel.SavedDraft
import com.eyther.lumbridge.features.analytics.domain.model.AnalyticsActionDomain
import com.eyther.lumbridge.features.analytics.domain.model.AnalyticsEventDomain
import com.eyther.lumbridge.features.analytics.domain.usecase.TrackAnalyticsEventUseCase
import com.eyther.lumbridge.features.expenses.domain.errors.ExpenseError
import com.eyther.lumbridge.features.expenses.domain.errors.ReceiptError
import com.eyther.lumbridge.features.expenses.domain.model.EnteredAmountDomain
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseCategoryDomain
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseDomain
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseFormDomain
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseReceiptDomain
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseSplitDomain
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseSplitMethodDomain
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseSplitSelectionDomain
import com.eyther.lumbridge.features.expenses.domain.model.MoneyDomain
import com.eyther.lumbridge.features.expenses.domain.model.OriginalAmountDomain
import com.eyther.lumbridge.features.expenses.domain.model.ReceiptPhotoDomain
import com.eyther.lumbridge.features.expenses.domain.usecase.GetExchangeRateUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.GetExpenseFormUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.GetExpenseReceiptUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.GetExpenseUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.PrepareReceiptPhotoUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.SaveExpenseReceiptUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.SaveExpenseUseCase
import com.eyther.lumbridge.features.expenses.generated.resources.Res
import com.eyther.lumbridge.features.expenses.generated.resources.people_left
import com.eyther.lumbridge.features.expenses.generated.resources.scan_no_total
import com.eyther.lumbridge.features.expenses.generated.resources.scan_refund
import com.eyther.lumbridge.features.expenses.presentation.mapper.toExpensesTextResource
import com.eyther.lumbridge.features.expenses.presentation.model.ReceiptScanUi
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.ExpenseFormScreenViewModelContract
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.ExpenseFormState
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.draft.ExpenseSplitSelectionSerializer
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.draft.PayingDraft
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import com.eyther.lumbridge.features.receipts.domain.model.BoughtItemDomain
import com.eyther.lumbridge.features.receipts.domain.model.ReceiptDomain
import com.eyther.lumbridge.features.receipts.domain.usecase.FindBoughtItemsUseCase
import com.eyther.lumbridge.features.receipts.domain.usecase.ReadReceiptUseCase
import com.eyther.lumbridge.features.shopping.domain.usecase.TickShoppingItemsUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.datetime.LocalDate
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

private const val TAG = "ExpenseFormScreenViewModel"

class ExpenseFormScreenViewModel(
    private val getExpenseReceiptUseCase: GetExpenseReceiptUseCase,
    private val prepareReceiptPhotoUseCase: PrepareReceiptPhotoUseCase,
    private val saveExpenseReceiptUseCase: SaveExpenseReceiptUseCase,
    private val readReceiptUseCase: ReadReceiptUseCase,
    private val findBoughtItemsUseCase: FindBoughtItemsUseCase,
    private val tickShoppingItemsUseCase: TickShoppingItemsUseCase,
    private val params: ExpenseFormScreenViewModelContract.Params,
    private val getExpenseFormUseCase: GetExpenseFormUseCase,
    private val getExpenseUseCase: GetExpenseUseCase,
    private val saveExpenseUseCase: SaveExpenseUseCase,
    private val context: HouseholdContextDomain,
    private val trackAnalyticsEventUseCase: TrackAnalyticsEventUseCase,
    private val getExchangeRateUseCase: GetExchangeRateUseCase,
    private val logManager: LogManager,
    savedStateHandle: SavedStateHandle,
) : ExpenseFormScreenViewModelContract() {
    /**
     * @param hasPhoto A receipt photo is chosen. The photo itself is too big to keep.
     * @param pickerOpen The camera or gallery is in front, and has not answered yet.
     * @param receiptVersion The receipt the photo goes over, as it was when the picker opened.
     * @param entryCurrency The currency the amount is typed in; null means the account's own.
     */
    @Serializable
    private data class InnerInputState(
        val accountId: String,
        val hasPhoto: Boolean = false,
        val pickerOpen: Boolean = false,
        val receiptVersion: Long? = null,
        val title: String = "",
        val amount: String = "",
        val paidBy: String = "",
        val occurredOn: LocalDate? = null,
        val category: ExpenseCategoryDomain = ExpenseCategoryDomain.OTHER,
        // The name in forms that were kept before an update.
        @SerialName("recurring") val repeats: Boolean = false,
        val entryCurrency: String? = null,
        val rate: String? = null,
        val rateIsCustom: Boolean = false,
        @Serializable(with = ExpenseSplitSelectionSerializer::class)
        val split: ExpenseSplitSelectionDomain =
            ExpenseSplitSelectionDomain(ExpenseSplitMethodDomain.EQUAL, emptySet()),
    ) {
        val expectsPhoto: Boolean
            get() = hasPhoto || pickerOpen
    }

    private data class ScannedInput(
        val title: String,
        val amount: String,
        val day: LocalDate,
        val category: ExpenseCategoryDomain,
    )

    private val inputState = MutableStateFlow(
        InnerInputState(
            accountId = params.accountId,
            paidBy = context.userId,
            occurredOn = today(context.timeZone),
            repeats = params.recurring && params.expenseId == null,
        ),
    )
    private val savedDraft = SavedDraft(
        savedStateHandle = savedStateHandle,
        serializer = InnerInputState.serializer(),
        linkedFields = listOf(
            setOf(
                InnerInputState::accountId,
                InnerInputState::amount,
                InnerInputState::entryCurrency,
                InnerInputState::rate,
                InnerInputState::rateIsCustom,
                InnerInputState::split,
            ),
        ),
        followingFields = setOf(InnerInputState::split),
        currentInput = { inputState.value },
    )

    // Until the form has opened, the account it was left on counts.
    private val accountId: String
        get() = (savedDraft.restoredInput ?: inputState.value).accountId
    private val expenseId: String = params.expenseId ?: savedDraft.newRecordId()
    private val lookUpId: String? = if (savedDraft.isRestored) expenseId else params.expenseId

    // Only the newest currency and account wait for a rate.
    private var rateJob: Job? = null

    // Preparing the photo and reading it, which Cancel stops.
    private var receiptJob: Job? = null

    // What the last receipt filled in. The next one may replace that, but nothing typed.
    private var scannedInput: ScannedInput? = null

    // What it holds, to look for again when the shopping lists could not be loaded.
    private var receiptRows: List<String> = emptyList()

    // Its first fields are there while its people load.
    private val startsEmpty: Boolean = lookUpId == null

    init {
        if (startsEmpty)
            savedDraft.open(recordId = expenseId, isNew = true, initial = inputState.value)
        // The camera may answer before the rest of what was kept can be shown.
        savedDraft.restoredInput?.let { kept ->
            inputState.value = inputState.value.withPhotoOf(kept)
        }
    }

    private val mutableState = MutableStateFlow(
        ExpenseFormState(
            userId = context.userId,
            today = today(context.timeZone),
            editing = params.expenseId != null,
            repeats = inputState.value.repeats,
            receipt = ExpenseReceiptDomain(expenseId = expenseId, accountId = accountId),
            receiptLoading = lookUpId != null,
            receiptReady = lookUpId == null,
            opensAtOnce = startsEmpty,
            redirectTo = when {
                savedDraft.wasSaved -> RedirectTo.Saved(amount = null, ticked = 0)
                params.scans && !savedDraft.isRestored -> RedirectTo.TakeReceiptPhoto
                else -> null
            },
        ),
    )
        .observeWith(viewModelScope) { state ->
            inputState.updateState(state) { input ->
                copy(
                    title = input.title,
                    amount = input.amount,
                    paidBy = input.paidBy,
                    occurredOn = input.occurredOn,
                    category = input.category,
                    repeats = input.repeats,
                    entryCurrency = input.entryCurrency,
                    rate = input.rate,
                    rateIsCustom = input.rateIsCustom,
                    split = input.split,
                )
            }
        }
        .launchWith(viewModelScope) { state ->
            if (!savedDraft.wasSaved) loadInitialData(state = state)
        }
    override val state = mutableState.asStateFlow()

    override fun onReceiptPickerOpened() {
        logManager.debug(TAG, "📝 onReceiptPickerOpened()")

        rememberReceiptVersion()
        rememberPhoto(chosen = inputState.value.hasPhoto, pickerOpen = true)
    }

    override fun onReceiptPickerCancelled() {
        logManager.debug(TAG, "📝 onReceiptPickerCancelled()")

        val hasPhoto = inputState.value.hasPhoto
        rememberPhoto(chosen = hasPhoto)
        mutableState.update { oldState ->
            oldState.copy(
                photoNotKept = oldState.photoNotKept && hasPhoto,
            )
        }
    }

    override fun onReceiptPicked(bytes: ByteArray) {
        logManager.debug(TAG, "📝 onReceiptPicked()")

        if (
            state.value.busy ||
                state.value.receiptPending ||
                state.value.receiptPreparing
        )
            return
        // Android can close the app behind the camera, so the form may still be loading.
        if (!inputState.value.pickerOpen) rememberReceiptVersion()
        rememberPhoto(chosen = true)
        mutableState.update { oldState ->
            oldState.copy(
                receiptPreparing = true,
                receiptError = oldState.receiptLoadError,
                photoNotKept = false,
            )
        }
        receiptJob = launch {
            when (val result = prepareReceiptPhotoUseCase(bytes = bytes)) {
                is AppResult.Success ->
                    if (state.value.editing)
                        mutableState.update { oldState ->
                            oldState.copy(
                                receiptPreparing = false,
                                receiptPhoto = result.value,
                            )
                        }
                    else readReceipt(photo = result.value)
                is AppResult.Failure -> {
                    rememberPhoto(chosen = holdsNeededPhoto() || !state.value.readyForInput)
                    mutableState.update { oldState ->
                        oldState.copy(
                            receiptPreparing = false,
                            receiptError = result.error.toExpensesTextResource(),
                        )
                    }
                }
            }
        }
    }

    /** Fills in what the photo says. Whatever it doesn't say is typed as always. */
    private suspend fun readReceipt(photo: ReceiptPhotoDomain) {
        mutableState.update { oldState ->
            oldState.copy(
                receiptPreparing = true,
                photoBeingRead = photo,
            )
        }
        val today = today(context.timeZone)
        val reading = readReceiptUseCase(photo = photo.data, today = today)
        val receipt = reading.getOrNull()
        val rows = receipt?.itemRows.orEmpty()
        val bought = findBoughtItemsUseCase(rows = rows)
        val items = bought.getOrNull().orEmpty()
        // The reading may be done before what was kept is back on the form.
        state.first { it.readyForInput }
        val scanned = ScannedInput(
            title = receipt?.shop.orEmpty(),
            amount = receipt?.totalMinor
                ?.let { MoneyDomain(minorUnits = it, currency = state.value.currency).inputText() }
                .orEmpty(),
            day = receipt?.day ?: today,
            category = if (receipt?.groceries == true || items.any { it.sure }) {
                ExpenseCategoryDomain.GROCERIES
            } else {
                ExpenseCategoryDomain.OTHER
            },
        )
        fillIn(scanned = scanned, today = today)
        receiptRows = rows
        mutableState.update { oldState ->
            oldState.copy(
                receiptPreparing = false,
                photoBeingRead = null,
                receiptPhoto = photo,
                scan = ReceiptScanUi(
                    notice = reading.totalNotice(),
                    keepsPhoto = oldState.scan?.keepsPhoto ?: true,
                )
                    .withBought(bought = bought),
            )
        }
        rememberPhoto(chosen = holdsNeededPhoto())
    }

    private fun ReceiptScanUi.withBought(bought: AppResult<List<BoughtItemDomain>>): ReceiptScanUi {
        val items = bought.getOrNull().orEmpty()
        return copy(
            items = items,
            tickedIds = items.filter { it.sure }.map { it.item.id }.toSet(),
            listsUnread = bought is AppResult.Failure,
        )
    }

    /** Why the total is still to be typed in, when it is. */
    private fun AppResult<ReceiptDomain>.totalNotice(): TextResource? =
        when (this) {
            is AppResult.Failure -> error.toExpensesTextResource()
            is AppResult.Success ->
                when {
                    value.refund -> TextResource.Resource(Res.string.scan_refund)
                    value.totalMinor == null -> TextResource.Resource(Res.string.scan_no_total)
                    else -> null
                }
        }

    /** Whether the form holds a photo that has to be added again if Android closes the app. */
    private fun holdsNeededPhoto(): Boolean {
        val scan = state.value.scan
        return state.value.receiptPhoto != null && (scan == null || scan.needsPhoto)
    }

    override fun onReadingCancelled() {
        logManager.debug(TAG, "📝 onReadingCancelled()")

        receiptJob?.cancel()
        mutableState.update { oldState ->
            oldState.copy(
                receiptPreparing = false,
                photoBeingRead = null,
            )
        }
        rememberPhoto(chosen = holdsNeededPhoto())
    }

    override fun onListsRetried() {
        logManager.debug(TAG, "📝 onListsRetried()")

        if (
            state.value.busy ||
                state.value.receiptPending ||
                state.value.receiptPreparing
        )
            return
        mutableState.update { oldState ->
            oldState.copy(
                receiptPreparing = true,
            )
        }
        receiptJob = launch {
            val bought = findBoughtItemsUseCase(rows = receiptRows)
            mutableState.update { oldState ->
                oldState.copy(
                    receiptPreparing = false,
                    scan = oldState.scan?.withBought(bought = bought),
                )
            }
            rememberPhoto(chosen = holdsNeededPhoto())
        }
    }

    /** Only goes over what is empty or what the receipt before this one said. */
    private fun fillIn(scanned: ScannedInput, today: LocalDate) {
        val before = scannedInput
        inputState.update { oldState ->
            val freeTitle = oldState.title.isBlank() || oldState.title == before?.title
            val freeAmount = oldState.amount.isBlank() || oldState.amount == before?.amount
            val freeDay = oldState.occurredOn == (before?.day ?: today)
            val earlierCategory = before?.category ?: ExpenseCategoryDomain.OTHER
            val freeCategory = oldState.category == earlierCategory
            oldState.copy(
                title = if (freeTitle) scanned.title else oldState.title,
                amount = if (freeAmount) scanned.amount else oldState.amount,
                occurredOn = if (freeDay) scanned.day else oldState.occurredOn,
                category = if (freeCategory) scanned.category else oldState.category,
            )
        }
        scannedInput = scanned
    }

    override fun onBoughtItemToggled(id: String) {
        logManager.debug(TAG, "📝 onBoughtItemToggled(id($id))")

        if (state.value.receiptPending || state.value.busy) return
        mutableState.update { oldState ->
            oldState.copy(
                scan = oldState.scan?.toggled(id = id),
            )
        }
    }

    override fun onKeepsPhotoChanged(value: Boolean) {
        logManager.debug(TAG, "📝 onKeepsPhotoChanged(value($value))")

        if (state.value.receiptPending || state.value.busy) return
        mutableState.update { oldState ->
            oldState.copy(
                scan = oldState.scan?.copy(
                    keepsPhoto = value,
                ),
            )
        }
        rememberPhoto(chosen = holdsNeededPhoto())
    }

    override fun onReceiptPickFailed(error: ReceiptError) {
        logManager.debug(TAG, "📝 onReceiptPickFailed()")

        rememberPhoto(chosen = inputState.value.hasPhoto || !state.value.readyForInput)
        mutableState.update { oldState ->
            oldState.copy(
                receiptError = error.toExpensesTextResource(),
            )
        }
    }

    override fun onReceiptDiscarded() {
        logManager.debug(TAG, "📝 onReceiptDiscarded()")

        if (state.value.busy || state.value.receiptPending) return
        receiptJob?.cancel()
        rememberPhoto(chosen = false)
        mutableState.update { oldState ->
            oldState.copy(
                receiptPhoto = null,
                photoBeingRead = null,
                receiptPreparing = false,
                scan = null,
                receiptError = oldState.receiptLoadError,
            )
        }
    }

    override fun onReceiptRetry() {
        logManager.debug(TAG, "📝 onReceiptRetry()")

        if (state.value.receiptPending) {
            save()
            return
        }
        if (state.value.receiptLoading || state.value.busy) return
        mutableState.update { oldState ->
            oldState.copy(
                receiptLoading = true,
                receiptError = null,
            )
        }
        launch { loadReceipt() }
    }

    override fun onKeepExpense() {
        logManager.debug(TAG, "📝 onKeepExpense()")

        if (!state.value.receiptPending || state.value.busy) return
        savedDraft.markSaved()
        mutableState.update { oldState ->
            oldState.copy(
                receiptPending = false,
                receiptPhoto = null,
                redirectTo = RedirectTo.Saved(amount = oldState.saveAmount, ticked = 0),
            )
        }
        launch { trackExpenseSaved() }
    }

    private fun rememberPhoto(chosen: Boolean, pickerOpen: Boolean = false) {
        inputState.update { oldState ->
            oldState.copy(
                hasPhoto = chosen,
                pickerOpen = pickerOpen,
                receiptVersion = if (chosen || pickerOpen) oldState.receiptVersion else null,
            )
        }
    }

    /** A photo already held hides the receipt, so it still goes over the one seen before it. */
    private fun rememberReceiptVersion() {
        if (!state.value.receiptReady || state.value.receiptPhoto != null) return
        inputState.update { oldState ->
            oldState.copy(
                receiptVersion = state.value.receipt?.version,
            )
        }
    }

    private fun InnerInputState.withPhotoOf(input: InnerInputState): InnerInputState =
        copy(
            hasPhoto = input.hasPhoto,
            pickerOpen = input.pickerOpen,
            receiptVersion = input.receiptVersion,
        )

    private suspend fun loadReceipt() {
        val result = getExpenseReceiptUseCase(expenseId = expenseId, accountId = accountId)
        mutableState.update { oldState ->
            when (result) {
                is AppResult.Success ->
                    oldState.copy(
                        receipt = result.value,
                        receiptLoading = false,
                        receiptReady = true,
                    )
                is AppResult.Failure ->
                    oldState.copy(
                        receiptLoading = false,
                        receiptError = result.error.toExpensesTextResource(),
                    )
            }
        }
    }

    override fun onTitleChanged(value: String) {
        logManager.debug(TAG, "📝 onTitleChanged()")

        if (state.value.receiptPending || state.value.busy) return
        inputState.update { oldState ->
            oldState.copy(
                title = value,
            )
        }
    }

    override fun onAmountChanged(value: String) {
        logManager.debug(TAG, "📝 onAmountChanged()")

        if (state.value.receiptPending || state.value.busy) return
        inputState.update { oldState ->
            oldState.copy(
                amount = value,
            )
        }
    }

    override fun onPayerChanged(value: String) {
        logManager.debug(TAG, "📝 onPayerChanged()")

        if (state.value.receiptPending || state.value.busy) return
        inputState.update { oldState ->
            oldState.copy(
                paidBy = value,
            )
        }
    }

    override fun onDateChanged(value: LocalDate) {
        logManager.debug(TAG, "📝 onDateChanged()")

        if (state.value.receiptPending || state.value.busy) return
        inputState.update { oldState ->
            oldState.copy(
                occurredOn = value,
            )
        }
    }

    override fun onCategoryChanged(value: ExpenseCategoryDomain) {
        logManager.debug(TAG, "📝 onCategoryChanged()")

        if (state.value.receiptPending || state.value.busy) return
        inputState.update { oldState ->
            oldState.copy(
                category = value,
            )
        }
    }

    override fun onRepeatsChanged(value: Boolean) {
        logManager.debug(TAG, "📝 onRepeatsChanged(value($value))")

        if (!state.value.canRepeat) return
        // Recurring bills repeat in the account's currency, where a rate cannot go stale.
        if (value) stopLoadingRate()
        inputState.update { oldState ->
            oldState.copy(
                repeats = value,
                entryCurrency = if (value) null else oldState.entryCurrency,
                rate = if (value) null else oldState.rate,
            )
        }
    }

    override fun onEntryCurrencyChanged(code: String) {
        logManager.debug(TAG, "📝 onEntryCurrencyChanged()")

        if (state.value.receiptPending || state.value.busy) return
        val accountCurrency = state.value.currency
        if (code == accountCurrency) {
            stopLoadingRate()
            inputState.update { oldState ->
                oldState.copy(
                    entryCurrency = null,
                    rate = null,
                    rateIsCustom = false,
                )
            }
            return
        }
        inputState.update { oldState ->
            oldState.copy(
                entryCurrency = code,
                rate = null,
                rateIsCustom = false,
                repeats = false,
            )
        }
        loadRate(from = code, to = accountCurrency)
    }

    override fun onRateChanged(value: String) {
        logManager.debug(TAG, "📝 onRateChanged()")

        val rate = OriginalAmountDomain.normalizeRate(value) ?: return
        inputState.update { oldState ->
            oldState.copy(
                rate = rate,
                rateIsCustom = true,
            )
        }
        stopLoadingRate()
    }

    private fun stopLoadingRate() {
        rateJob?.cancel()
        mutableState.update { oldState ->
            oldState.copy(
                rateLoading = false,
                rateError = null,
            )
        }
    }

    private fun loadRate(from: String, to: String) {
        rateJob?.cancel()
        mutableState.update { oldState ->
            oldState.copy(
                rateLoading = true,
                rateError = null,
            )
        }
        rateJob = launch {
            val result = getExchangeRateUseCase(from = from, to = to)
            if (result is AppResult.Success)
                inputState.update { oldState ->
                    oldState.copy(
                        rate = result.value,
                    )
                }
            mutableState.update { oldState ->
                oldState.copy(
                    rateLoading = false,
                    rateError = result.errorOrNull()?.toExpensesTextResource(),
                )
            }
        }
    }

    override fun onAccountChanged(id: String) {
        logManager.debug(TAG, "📝 onAccountChanged(id($id))")

        if (!state.value.canChooseAccount || id == accountId) return
        mutableState.update { oldState ->
            oldState.copy(
                switchingAccount = true,
                error = null,
            )
        }
        launch {
            val result = getExpenseFormUseCase(accountId = id, expenseId = null)
            if (result is AppResult.Success) {
                val data = result.value
                savedDraft.startFrom(initial = newInput(data = data))
                // A foreign amount converts into the new account's currency instead.
                val entryCurrency = inputState.value.entryCurrency
                when {
                    entryCurrency == data.account.currency -> {
                        stopLoadingRate()
                        inputState.update { oldState ->
                            oldState.copy(
                                entryCurrency = null,
                                rate = null,
                            )
                        }
                    }
                    entryCurrency != null -> {
                        inputState.update { oldState ->
                            oldState.copy(
                                rate = null,
                                rateIsCustom = false,
                            )
                        }
                        loadRate(from = entryCurrency, to = data.account.currency)
                    }
                }
                inputState.update { oldState ->
                    oldState.copy(
                        accountId = data.account.id,
                        paidBy = if (data.members.any { it.id == oldState.paidBy }) {
                            oldState.paidBy
                        } else {
                            context.userId
                        },
                        split = ExpenseSplitSelectionDomain.equal(
                            memberIds = data.members.map { it.id }.toSet(),
                        ),
                    )
                }
            }
            mutableState.update { oldState ->
                when (result) {
                    is AppResult.Success ->
                        oldState.copy(
                            switchingAccount = false,
                            account = result.value.account,
                            members = result.value.members,
                            receipt = oldState.receipt?.copy(
                                accountId = result.value.account.id,
                            ),
                        )
                    is AppResult.Failure ->
                        oldState.copy(
                            switchingAccount = false,
                            error = result.error.toExpensesTextResource(),
                        )
                }
            }
        }
    }

    override fun onSplitParticipantToggled(id: String) {
        logManager.debug(TAG, "📝 onSplitParticipantToggled(id($id))")

        if (state.value.receiptPending || state.value.busy) return
        inputState.update { oldState ->
            val split = oldState.split
            if (split.method != ExpenseSplitMethodDomain.EQUAL) return@update oldState
            val participants = if (id in split.participants) {
                split.participants - id
            } else {
                split.participants + id
            }
            // Someone always carries the cost.
            if (participants.isEmpty()) oldState
            else oldState.copy(
                split = split.copy(
                    participants = participants,
                ),
            )
        }
    }

    override fun onEditSplit() {
        logManager.debug(TAG, "📝 onEditSplit()")

        if (state.value.busy || state.value.loading) return
        val result = safeCall { state.value.enteredAmount.accountMinor() }
        mutableState.update { oldState ->
            when (result) {
                is AppResult.Success ->
                    oldState.copy(
                        redirectTo = RedirectTo.EditSplit(amountMinor = result.value),
                    )
                is AppResult.Failure -> oldState.copy(
                    error = result.error.toExpensesTextResource(),
                )
            }
        }
    }

    override fun onSplitConfirmed(selection: ExpenseSplitSelectionDomain) {
        logManager.debug(TAG, "📝 onSplitConfirmed()")

        if (state.value.receiptPending || state.value.busy) return
        inputState.update { oldState ->
            oldState.copy(
                split = selection,
            )
        }
    }

    override fun onSave() {
        logManager.debug(TAG, "📝 onSave()")

        save()
    }

    private fun save() {
        if (!state.value.canSave) return
        val account = state.value.account ?: return
        val input = inputState.value
        val before = state.value.expense
        val scan = state.value.scan
        val photo = if (scan?.keepsPhoto == false) null else state.value.receiptPhoto
        val tickedIds = scan?.tickedIds.orEmpty()
        // The server refuses the photo when somebody else has changed the receipt since.
        val receipt = state.value.receipt?.let { current ->
            current.copy(version = input.receiptVersion ?: current.version)
        }
        val financialAlreadySaved = state.value.receiptPending
        mutableState.update { oldState ->
            oldState.copy(
                busy = true,
                error = null,
            )
        }
        launch {
            val result = safeCall {
                if (!financialAlreadySaved) {
                    val entered = EnteredAmountDomain(
                        text = input.amount,
                        currency = input.entryCurrency ?: account.currency,
                        accountCurrency = account.currency,
                        rate = input.rate,
                    )
                    val amountMinor = entered.accountMinor()
                    val expense = ExpenseDomain(
                        id = expenseId,
                        title = input.title,
                        amountMinor = amountMinor,
                        paidBy = input.paidBy,
                        category = input.category,
                        occurredOn = input.occurredOn ?: throw ExpenseError.InvalidPaymentDate(),
                        shares = ExpenseSplitDomain.resolve(
                            amountMinor = amountMinor,
                            selection = input.split,
                        ),
                        // An edit keeps it: what it changes goes in `repeats` below.
                        recurring = before?.recurring ?: input.repeats,
                        original = entered.original(),
                        accountId = account.id,
                        version = before?.version ?: 0,
                        createdBy = before?.createdBy ?: context.userId,
                        splitMethod = input.split.method,
                        splitValues = input.split.values,
                    )
                    saveExpenseUseCase(
                        expense = expense,
                        repeats = input.repeatChange(before = before),
                    )
                        .getOrThrow()
                    if (photo != null || tickedIds.isNotEmpty())
                        mutableState.update { oldState ->
                            oldState.copy(
                                receiptPending = true,
                            )
                        }
                }
                if (photo != null && receipt != null) {
                    val savedReceipt = saveExpenseReceiptUseCase(receipt = receipt, photo = photo)
                        .getOrThrow()
                    // Trying again after this only has the ticks left to do.
                    mutableState.update { oldState ->
                        oldState.copy(
                            receiptPhoto = null,
                            receipt = savedReceipt,
                        )
                    }
                }
                tickShoppingItemsUseCase(itemIds = tickedIds).getOrThrow()
            }
            if (result is AppResult.Success) {
                savedDraft.markSaved()
                trackExpenseSaved()
            }
            mutableState.update { oldState ->
                when (result) {
                    is AppResult.Success ->
                        oldState.copy(
                            busy = false,
                            receiptPending = false,
                            receiptPhoto = null,
                            redirectTo = RedirectTo.Saved(
                                amount = oldState.saveAmount,
                                ticked = tickedIds.size,
                            ),
                        )
                    is AppResult.Failure ->
                        oldState.copy(
                            busy = false,
                            error = if (oldState.receiptPending) {
                                null
                            } else {
                                result.error.toExpensesTextResource()
                            },
                            receiptError = if (oldState.receiptPending) {
                                result.error.toExpensesTextResource()
                            } else {
                                oldState.receiptError
                            },
                        )
                }
            }
        }
    }

    override fun onContentChanged() {
        logManager.debug(TAG, "📝 onContentChanged()")

        val before = state.value.expense ?: return
        launch {
            val result = getExpenseUseCase(id = before.id, accountId = before.accountId)
            // If it can't be read, the form stays as it is, and the server still checks the save.
            val now = result.getOrNull()
            if (now == null) return@launch
            inputState.update { oldState ->
                val untouched = oldState.repeats == before.repeats
                oldState.copy(
                    repeats = if (untouched) now.repeats else oldState.repeats,
                )
            }
            mutableState.update { oldState ->
                oldState.copy(
                    expense = oldState.expense?.copy(
                        recurring = now.recurring,
                        billId = now.billId,
                        repeats = now.repeats,
                        managesBill = now.managesBill,
                    ),
                )
            }
        }
    }

    private suspend fun trackExpenseSaved() {
        trackAnalyticsEventUseCase(
            event = AnalyticsEventDomain.ActionCompleted(
                action = if (params.expenseId == null) {
                    AnalyticsActionDomain.EXPENSE_RECORDED
                } else {
                    AnalyticsActionDomain.EXPENSE_UPDATED
                },
            ),
        )
    }

    override fun onRetry() {
        logManager.debug(TAG, "📝 onRetry()")

        mutableState.update { oldState ->
            oldState.copy(
                loading = oldState.account == null,
                error = null,
            )
        }
        launch { loadInitialData(state = mutableState, refreshReferences = true) }
    }

    override fun onDismissError() {
        logManager.debug(TAG, "📝 onDismissError()")

        mutableState.update { oldState ->
            oldState.copy(
                error = null,
            )
        }
    }

    override fun onNavigationHandled() {
        logManager.debug(TAG, "📝 onNavigationHandled()")

        mutableState.update { oldState ->
            oldState.copy(
                redirectTo = null,
            )
        }
    }

    /** Refreshing identities must not replace an in-progress expense draft. */
    private suspend fun loadInitialData(
        state: MutableStateFlow<ExpenseFormState>,
        refreshReferences: Boolean = false,
    ) {
        when (
            val result = getExpenseFormUseCase(
                accountId = accountId,
                expenseId = lookUpId,
                refreshReferences = refreshReferences,
                mayBeMissing = params.expenseId == null,
            )
        ) {
            is AppResult.Success -> {
                val data = result.value
                if (params.expenseId == null && data.expense != null) {
                    openSavedExpense(expense = data.expense, state = state)
                    return
                }
                openForm(data = data, state = state)
                state.update { oldState ->
                    oldState.copy(
                        account = data.account,
                        accounts = data.accounts,
                        members = data.members,
                        expense = oldState.expense ?: data.expense,
                        receipt = oldState.receipt?.copy(
                            accountId = data.account.id,
                        ),
                        receiptLoading = oldState.receiptLoading && data.expense != null,
                        receiptReady = oldState.receiptReady || data.expense == null,
                        loading = false,
                        error = null,
                    )
                }
                if (!state.value.receiptReady) loadReceipt()
            }
            is AppResult.Failure ->
                state.update { oldState ->
                    oldState.copy(
                        loading = false,
                        error = result.error.toExpensesTextResource(),
                    )
                }
        }
    }

    /**
     * An earlier save did arrive, and the server takes no second one that says something else.
     * The photo goes after the expense, so it may not have made it.
     */
    private fun openSavedExpense(
        expense: ExpenseDomain,
        state: MutableStateFlow<ExpenseFormState>,
    ) {
        state.update { oldState ->
            oldState.copy(
                redirectTo = RedirectTo.AlreadySaved(
                    accountId = expense.accountId,
                    expenseId = expense.id,
                    photoMayBeMissing = inputState.value.expectsPhoto,
                ),
            )
        }
    }

    /** Fills the form once; loading its people again leaves what was typed alone. */
    private fun openForm(data: ExpenseFormDomain, state: MutableStateFlow<ExpenseFormState>) {
        if (state.value.account != null) return
        val expense = data.expense
        val initial = expense?.toInput(currency = data.account.currency) ?: newInput(data = data)
        val draft = if (startsEmpty) {
            savedDraft.startFrom(initial = initial)
            OpenedDraft(
                input = inputState.value.copy(
                    accountId = initial.accountId,
                    split = initial.split,
                ),
            )
        } else {
            savedDraft.open(recordId = expenseId, isNew = expense == null, initial = initial)
        }
        val input = draft.input
        val typed = PayingDraft(paidBy = input.paidBy, split = input.split)
        val people = typed.among(
            memberIds = data.members.map { it.id }.toSet(),
            initial = PayingDraft(paidBy = initial.paidBy, split = initial.split),
        )
        val expectsPhoto = inputState.value.expectsPhoto
        inputState.value = input.withPhotoOf(inputState.value).copy(
            paidBy = people.paidBy,
            split = people.split,
        )
        state.update { oldState ->
            oldState.copy(
                notice = if (people != typed) {
                    TextResource.Resource(Res.string.people_left)
                } else {
                    draft.notice
                },
                photoNotKept = expectsPhoto &&
                    !startsEmpty &&
                    !oldState.receiptPreparing &&
                    oldState.receiptPhoto == null,
            )
        }
        if (input.entryCurrency != null && input.rate == null)
            loadRate(from = input.entryCurrency, to = data.account.currency)
    }

    /** What an edit changes about the repeating; null when it stays as it was, or is new. */
    private fun InnerInputState.repeatChange(before: ExpenseDomain?): Boolean? =
        if (before == null || before.repeats == repeats) null else repeats

    private fun newInput(data: ExpenseFormDomain): InnerInputState =
        InnerInputState(
            accountId = data.account.id,
            paidBy = context.userId,
            occurredOn = today(context.timeZone),
            repeats = params.recurring,
            split = ExpenseSplitSelectionDomain.equal(
                memberIds = data.members.map { it.id }.toSet(),
            ),
        )

    private fun ExpenseDomain.toInput(currency: String): InnerInputState =
        InnerInputState(
            accountId = accountId,
            title = title.trim(),
            amount = MoneyDomain(
                minorUnits = original?.amountMinor ?: amountMinor,
                currency = original?.currency ?: currency,
            )
                .inputText(),
            entryCurrency = original?.currency,
            rate = original?.rate,
            rateIsCustom = original != null,
            paidBy = paidBy,
            occurredOn = occurredOn,
            category = category,
            repeats = repeats,
            split = ExpenseSplitSelectionDomain(
                method = splitMethod,
                participants = shares.keys,
                values = splitValues.ifEmpty { shares },
            ),
        )
}
