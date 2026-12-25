package com.eyther.lumbridge.features.expenses.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.eyther.lumbridge.core.coroutines.extensions.delayAtLeast
import com.eyther.lumbridge.core.coroutines.stateflow.launchWith
import com.eyther.lumbridge.core.domain.today
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.core.presentation.components.snackbar.DEFAULT_ALERT_DURATION
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.expenses.domain.errors.ReceiptError
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseDomain
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseReceiptDomain
import com.eyther.lumbridge.features.expenses.domain.usecase.DeleteExpenseUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.DownloadReceiptPhotoUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.GetExpenseFormUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.GetExpenseReceiptUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.PrepareReceiptPhotoUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.RemoveExpenseReceiptUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.SaveExpenseReceiptUseCase
import com.eyther.lumbridge.features.expenses.generated.resources.Res
import com.eyther.lumbridge.features.expenses.generated.resources.receipt_deleted
import com.eyther.lumbridge.features.expenses.generated.resources.receipt_saved
import com.eyther.lumbridge.features.expenses.presentation.mapper.toExpensesTextResource
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.ExpenseDetailsScreenViewModelContract
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.ExpenseDetailsScreenViewModelContract.RedirectTo
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.ExpenseDetailsState
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

private const val TAG = "ExpenseDetailsScreenViewModel"

class ExpenseDetailsScreenViewModel(
    private val getExpenseReceiptUseCase: GetExpenseReceiptUseCase,
    private val downloadReceiptPhotoUseCase: DownloadReceiptPhotoUseCase,
    private val prepareReceiptPhotoUseCase: PrepareReceiptPhotoUseCase,
    private val saveExpenseReceiptUseCase: SaveExpenseReceiptUseCase,
    private val removeExpenseReceiptUseCase: RemoveExpenseReceiptUseCase,
    private val params: ExpenseDetailsScreenViewModelContract.Params,
    private val getExpenseFormUseCase: GetExpenseFormUseCase,
    private val deleteExpenseUseCase: DeleteExpenseUseCase,
    private val context: HouseholdContextDomain,
    private val logManager: LogManager,
) : ExpenseDetailsScreenViewModelContract() {
    private var expenseToDelete: ExpenseDomain? = null
    private var reading: Boolean = false
    private var contentRefreshPending: Boolean = false
    private var receiptReadRevision: Long = 0
    private var receiptAtDraft: ExpenseReceiptDomain? = null
    private var receiptToDelete: ExpenseReceiptDomain? = null
    private var successJob: Job? = null
    private var receiptPreviewJob: Job? = null
    private val mutableState = MutableStateFlow(
        ExpenseDetailsState(userId = context.userId, receiptLoading = true),
    )
        .launchWith(viewModelScope) { state ->
            loadDetails(state = state)
        }
    override val state = mutableState.asStateFlow()

    override fun onReceiptPicked(bytes: ByteArray) {
        logManager.debug(TAG, "📝 onReceiptPicked()")

        if (!state.value.canEdit || !state.value.receiptReady || state.value.receiptPreparing)
            return
        receiptAtDraft = state.value.receipt
        mutableState.update { oldState ->
            oldState.copy(
                receiptPreparing = true,
                receiptError = null,
            )
        }
        launch {
            val result = prepareReceiptPhotoUseCase(bytes = bytes)
            mutableState.update { oldState ->
                when (result) {
                    is AppResult.Success ->
                        oldState.copy(
                            receiptPhoto = result.value,
                            receiptPreparing = false,
                        )
                    is AppResult.Failure ->
                        oldState.copy(
                            receiptPreparing = false,
                            receiptError = result.error.toExpensesTextResource(),
                        )
                }
            }
        }
    }

    override fun onReceiptPickFailed(error: ReceiptError) {
        logManager.debug(TAG, "📝 onReceiptPickFailed()")

        mutableState.update { oldState ->
            oldState.copy(
                receiptError = error.toExpensesTextResource(),
            )
        }
    }

    override fun onReceiptDiscarded() {
        logManager.debug(TAG, "📝 onReceiptDiscarded()")

        if (state.value.busy) return
        receiptAtDraft = null
        mutableState.update { oldState ->
            oldState.copy(
                receiptPhoto = null,
                receiptError = null,
            )
        }
    }

    override fun onReceiptRetry() {
        logManager.debug(TAG, "📝 onReceiptRetry()")

        if (state.value.busy || state.value.receiptLoading) return
        mutableState.update { oldState ->
            oldState.copy(
                receiptLoading = true,
                receiptError = null,
                receiptPreviewAttempt = oldState.receiptPreviewAttempt + 1L,
            )
        }
        launch { loadReceipt() }
    }

    override fun onReceiptSave() {
        logManager.debug(TAG, "📝 onReceiptSave()")

        val photo = state.value.receiptPhoto ?: return
        val receipt = receiptAtDraft ?: return
        if (!state.value.canEdit || state.value.receiptPreparing) return
        mutableState.update { oldState ->
            oldState.copy(
                busy = true,
                receiptError = null,
                receiptLoading = false,
                receiptPreviewLoading = false,
            )
        }
        receiptReadRevision++
        receiptPreviewJob?.cancel()
        launch {
            val result = saveExpenseReceiptUseCase(receipt = receipt, photo = photo)
            mutableState.update { oldState ->
                when (result) {
                    is AppResult.Success ->
                        oldState.copy(
                            busy = false,
                            receiptPhoto = null,
                            receipt = result.value,
                            receiptPreview = result.value.objectPath?.let {
                                photo.copy(
                                    id = it,
                                )
                            },
                            receiptPreviewLoading = false,
                        )
                    is AppResult.Failure ->
                        oldState.copy(
                            busy = false,
                            receiptError = result.error.toExpensesTextResource(),
                        )
                }
            }
            if (result is AppResult.Success)
                showReceiptSuccess(TextResource.Resource(Res.string.receipt_saved))
        }
    }

    override fun onReceiptDeleteRequested() {
        logManager.debug(TAG, "📝 onReceiptDeleteRequested()")

        if (!state.value.canEdit || state.value.receipt?.objectPath == null) return
        receiptToDelete = state.value.receipt
        mutableState.update { oldState ->
            oldState.copy(
                showReceiptDeletion = true,
                receiptError = null,
            )
        }
    }

    override fun onReceiptDeleteCancelled() {
        logManager.debug(TAG, "📝 onReceiptDeleteCancelled()")

        if (state.value.busy) return
        receiptToDelete = null
        mutableState.update { oldState ->
            oldState.copy(
                showReceiptDeletion = false,
                receiptError = null,
            )
        }
    }

    override fun onReceiptDeleteConfirmed() {
        logManager.debug(TAG, "📝 onReceiptDeleteConfirmed()")

        val receipt = receiptToDelete ?: return
        if (!state.value.showReceiptDeletion || !state.value.canEdit) return
        mutableState.update { oldState ->
            oldState.copy(
                busy = true,
                receiptError = null,
                receiptLoading = false,
                receiptPreviewLoading = false,
            )
        }
        receiptReadRevision++
        receiptPreviewJob?.cancel()
        launch {
            val result = removeExpenseReceiptUseCase(receipt = receipt)
            mutableState.update { oldState ->
                when (result) {
                    is AppResult.Success ->
                        oldState.copy(
                            busy = false,
                            receipt = result.value,
                            receiptPreview = null,
                            receiptPreviewLoading = false,
                            showReceiptDeletion = false,
                        )
                    is AppResult.Failure ->
                        oldState.copy(
                            busy = false,
                            receiptError = result.error.toExpensesTextResource(),
                        )
                }
            }
            if (result is AppResult.Success)
                showReceiptSuccess(TextResource.Resource(Res.string.receipt_deleted))
        }
    }

    override fun onFeedbackDismissed() {
        logManager.debug(TAG, "📝 onFeedbackDismissed()")

        successJob?.cancel()
        mutableState.update { oldState ->
            oldState.copy(
                successMessage = null,
            )
        }
    }

    private fun showReceiptSuccess(message: TextResource) {
        successJob?.cancel()
        mutableState.update { oldState ->
            oldState.copy(
                successMessage = message,
            )
        }
        successJob = launch {
            delay(DEFAULT_ALERT_DURATION)
            mutableState.update { oldState ->
                oldState.copy(
                    successMessage = null,
                )
            }
        }
    }

    private suspend fun loadReceipt() {
        val revision = ++receiptReadRevision
        receiptPreviewJob?.cancel()
        val result = getExpenseReceiptUseCase(
            expenseId = params.expenseId,
            accountId = params.accountId,
        )
        if (revision != receiptReadRevision) return
        mutableState.update { oldState ->
            when (result) {
                is AppResult.Success ->
                    oldState.copy(
                        receipt = result.value,
                        receiptPreview = if (
                            oldState.receiptPreview?.id == result.value.objectPath
                        ) {
                            oldState.receiptPreview
                        } else {
                            null
                        },
                        receiptReady = true,
                        receiptLoading = false,
                        receiptPreviewLoading = false,
                        receiptError = if (oldState.receiptPhoto == null) {
                            null
                        } else {
                            oldState.receiptError
                        },
                    )
                is AppResult.Failure ->
                    oldState.copy(
                        receiptLoading = false,
                        receiptPreviewLoading = false,
                        receiptError = result.error.toExpensesTextResource(),
                    )
            }
        }
        if (result is AppResult.Success && result.value.objectPath != null)
            loadReceiptPreview(receipt = result.value, revision = revision)
    }

    private fun loadReceiptPreview(receipt: ExpenseReceiptDomain, revision: Long) {
        val path = receipt.objectPath ?: return
        if (state.value.receiptPreview?.id == path) return
        receiptPreviewJob?.cancel()
        mutableState.update { oldState ->
            oldState.copy(
                receiptPreviewLoading = true,
            )
        }
        receiptPreviewJob = launch {
            val result = downloadReceiptPhotoUseCase(receipt = receipt)
            if (revision != receiptReadRevision) return@launch
            mutableState.update { oldState ->
                when (result) {
                    is AppResult.Success ->
                        oldState.copy(
                            receiptPreview = result.value.copy(
                                id = path,
                            ),
                            receiptPreviewLoading = false,
                        )
                    is AppResult.Failure ->
                        oldState.copy(
                            receiptPreviewLoading = false,
                            receiptError = if (
                                oldState.receiptPhoto == null &&
                                !oldState.receiptPreparing
                            ) {
                                result.error.toExpensesTextResource()
                            } else {
                                oldState.receiptError
                            },
                        )
                }
            }
        }
    }

    override fun onRefresh() {
        logManager.debug(TAG, "📝 onRefresh()")

        if (
            reading ||
                state.value.loading ||
                state.value.refreshing ||
                state.value.busy ||
                state.value.showDeleteConfirmation ||
                state.value.showReceiptDeletion ||
                state.value.receiptPhoto != null ||
                state.value.receiptPreparing
        )
            return
        mutableState.update { oldState ->
            oldState.copy(
                refreshing = true,
                error = null,
            )
        }
        launch { loadDetails(state = mutableState) }
    }

    override fun onContentChanged() {
        logManager.debug(TAG, "📝 onContentChanged()")

        if (
            state.value.loading ||
                state.value.busy ||
                state.value.redirectTo != null ||
                state.value.receiptPhoto != null ||
                state.value.showDeleteConfirmation ||
                state.value.showReceiptDeletion
        )
            return
        if (reading || state.value.refreshing) {
            contentRefreshPending = true
            return
        }
        launch { loadDetails(state = mutableState) }
    }

    override fun onDeleteRequested() {
        logManager.debug(TAG, "📝 onDeleteRequested()")

        if (!state.value.canEdit || state.value.showDeleteConfirmation) return
        expenseToDelete = state.value.expense ?: return
        mutableState.update { oldState ->
            oldState.copy(
                showDeleteConfirmation = true,
                deleteError = null,
            )
        }
    }

    override fun onDeleteCancelled() {
        logManager.debug(TAG, "📝 onDeleteCancelled()")

        if (state.value.busy) return
        expenseToDelete = null
        mutableState.update { oldState ->
            oldState.copy(
                showDeleteConfirmation = false,
                deleteError = null,
            )
        }
    }

    override fun onDeleteConfirmed() {
        logManager.debug(TAG, "📝 onDeleteConfirmed()")

        if (!state.value.showDeleteConfirmation || state.value.busy) return
        val expense = expenseToDelete ?: return
        mutableState.update { oldState ->
            oldState.copy(
                busy = true,
                deleteError = null,
            )
        }
        launch {
            val result = deleteExpenseUseCase(expense = expense)
            mutableState.update { oldState ->
                when (result) {
                    is AppResult.Success ->
                        oldState.copy(
                            busy = false,
                            redirectTo = RedirectTo.Deleted,
                            showDeleteConfirmation = false,
                        )
                    is AppResult.Failure ->
                        oldState.copy(
                            busy = false,
                            deleteError = result.error.toExpensesTextResource(),
                        )
                }
            }
        }
    }

    override fun onDismissError() {
        logManager.debug(TAG, "📝 onDismissError()")

        mutableState.update { oldState ->
            oldState.copy(
                error = null,
            )
        }
    }

    private suspend fun loadDetails(state: MutableStateFlow<ExpenseDetailsState>) {
        reading = true
        try {
            when (
                val result = delayAtLeast(
                    timeToWaitInMillis = if (state.value.loading || state.value.refreshing) {
                        300L
                    } else {
                        0L
                    },
                ) {
                    getExpenseFormUseCase(
                        accountId = params.accountId,
                        expenseId = params.expenseId,
                        refreshReferences = true,
                    )
                }
            ) {
                is AppResult.Success -> {
                    state.update { oldState ->
                        oldState.copy(
                            account = result.value.account,
                            expense = result.value.expense,
                            members = result.value.members,
                            today = today(context.timeZone),
                            loading = false,
                            refreshing = false,
                            error = null,
                        )
                    }
                    loadReceipt()
                }
                is AppResult.Failure ->
                    state.update { oldState ->
                        oldState.copy(
                            loading = false,
                            refreshing = false,
                            error = result.error.toExpensesTextResource(),
                        )
                    }
            }
        } finally {
            reading = false
            if (contentRefreshPending) {
                contentRefreshPending = false
                onContentChanged()
            }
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
}
