package com.eyther.lumbridge.features.account.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.eyther.lumbridge.core.coroutines.extensions.delayFirstAtLeast
import com.eyther.lumbridge.core.coroutines.stateflow.observeWith
import com.eyther.lumbridge.core.coroutines.stateflow.updateState
import com.eyther.lumbridge.core.domain.errors.AppError
import com.eyther.lumbridge.core.domain.inSavedOrder
import com.eyther.lumbridge.core.domain.newId
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.core.presentation.components.snackbar.DEFAULT_ALERT_DURATION
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.account.domain.model.PaymentHandlesDomain
import com.eyther.lumbridge.features.account.domain.model.PaymentOptionDomain
import com.eyther.lumbridge.features.account.domain.model.PaymentOptionKindDomain
import com.eyther.lumbridge.features.account.domain.usecase.GetPaymentHandlesUseCase
import com.eyther.lumbridge.features.account.domain.usecase.SavePaymentHandlesUseCase
import com.eyther.lumbridge.features.account.generated.resources.Res
import com.eyther.lumbridge.features.account.generated.resources.payment_option_deleted
import com.eyther.lumbridge.features.account.generated.resources.payment_option_saved
import com.eyther.lumbridge.features.account.presentation.mapper.toAccountTextResource
import com.eyther.lumbridge.features.account.presentation.viewmodel.contracts.PaymentOptionsScreenViewModelContract
import com.eyther.lumbridge.features.account.presentation.viewmodel.contracts.PaymentOptionsState
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val TAG = "PaymentOptionsScreenViewModel"

@OptIn(ExperimentalCoroutinesApi::class)
class PaymentOptionsScreenViewModel(
    private val params: PaymentOptionsScreenViewModelContract.Params,
    private val getPaymentHandlesUseCase: GetPaymentHandlesUseCase,
    private val savePaymentHandlesUseCase: SavePaymentHandlesUseCase,
    private val logManager: LogManager,
) : PaymentOptionsScreenViewModelContract() {
    private val inputState = MutableStateFlow<PaymentOptionDomain?>(null)
    private val refreshRequests = MutableStateFlow(0)
    private var feedbackJob: Job? = null
    private val mutableState = MutableStateFlow(PaymentOptionsState())
        .observeWith(viewModelScope) { state ->
            inputState.updateState(state) { input ->
                copy(
                    form = input,
                )
            }
        }
        .observeWith(viewModelScope) { state ->
            refreshRequests
                .flatMapLatest {
                    // What is read during a save may be from before it. The save asks again after.
                    if (state.value.busy) return@flatMapLatest emptyFlow()
                    flow { emit(getPaymentHandlesUseCase(userIds = listOf(params.userId))) }
                        .delayFirstAtLeast(
                            enabled = state.value.loading || state.value.refreshing,
                        )
                }
                .updateState(state) { result ->
                    when (result) {
                        is AppResult.Success ->
                            copy(
                                options = result.value
                                    .flatMap { it.options }
                                    .toImmutableList(),
                                loading = false,
                                refreshing = false,
                                loadError = null,
                            )
                        is AppResult.Failure ->
                            copy(
                                loading = false,
                                refreshing = false,
                                loadError = result.error.toAccountTextResource(),
                            )
                    }
                }
        }

    override val state = mutableState.asStateFlow()

    override fun onRefresh() {
        logManager.debug(TAG, "📝 onRefresh()")

        if (state.value.refreshing || state.value.busy) return
        mutableState.update { oldState ->
            oldState.copy(
                refreshing = true,
                loadError = null,
                orderError = null,
            )
        }
        readAgain()
    }

    override fun onAdd() {
        logManager.debug(TAG, "📝 onAdd()")

        if (state.value.busy || !state.value.canAdd) return
        openForm(
            option = PaymentOptionDomain(
                id = newId(),
                kind = nextKind(),
                value = "",
            ),
        )
    }

    override fun onEdit(option: PaymentOptionDomain) {
        logManager.debug(TAG, "📝 onEdit(kind(${option.kind}))")

        if (!state.value.busy) openForm(option = option)
    }

    override fun onKindChanged(kind: PaymentOptionKindDomain) {
        logManager.debug(TAG, "📝 onKindChanged(kind($kind))")

        changeInput { input ->
            // A phone number is no IBAN: only the same kind keeps what was typed.
            input.copy(kind = kind, value = if (kind == input.kind) input.value else "")
        }
    }

    override fun onValueChanged(value: String) {
        logManager.debug(TAG, "📝 onValueChanged()")

        changeInput { it.copy(value = value.take(PaymentOptionDomain.MAX_VALUE_LENGTH)) }
    }

    override fun onNameChanged(value: String) {
        logManager.debug(TAG, "📝 onNameChanged()")

        changeInput { it.copy(name = value.take(PaymentOptionDomain.MAX_NAME_LENGTH)) }
    }

    override fun onSave() {
        logManager.debug(TAG, "📝 onSave()")

        val option = inputState.value ?: return
        val options = state.value.options ?: return
        if (!state.value.canSave) return
        val changed = if (state.value.isNew) {
            options + option
        } else {
            options.map { if (it.id == option.id) option else it }
        }
        mutableState.update { oldState ->
            oldState.copy(
                formError = null,
            )
        }
        save(
            options = changed,
            onSaved = {
                inputState.value = null
                showFeedback(message = TextResource.Resource(Res.string.payment_option_saved))
            },
            onFailed = { error ->
                mutableState.update { oldState ->
                    oldState.copy(
                        formError = error.toAccountTextResource(),
                    )
                }
            },
        )
    }

    override fun onCloseForm() {
        logManager.debug(TAG, "📝 onCloseForm()")

        if (!state.value.busy) inputState.value = null
    }

    override fun onReorder(ids: List<String>) {
        logManager.debug(TAG, "📝 onReorder()")

        val before = state.value.options ?: return
        if (state.value.busy) return
        val after = before.inSavedOrder(order = ids) { it.id }.toImmutableList()
        // It stays where it was dropped while it saves, and goes back if it could not be.
        mutableState.update { oldState ->
            oldState.copy(
                options = after,
                orderError = null,
            )
        }
        save(
            options = after,
            onSaved = {},
            onFailed = { error ->
                mutableState.update { oldState ->
                    oldState.copy(
                        options = before,
                        orderError = error.toAccountTextResource(),
                    )
                }
            },
        )
    }

    override fun onDelete() {
        logManager.debug(TAG, "📝 onDelete()")

        val option = state.value.shown.firstOrNull { it.id == inputState.value?.id }
        if (option == null || state.value.busy) return
        mutableState.update { oldState ->
            oldState.copy(
                deleting = option,
                deleteError = null,
                formError = null,
            )
        }
    }

    override fun onConfirmDelete() {
        logManager.debug(TAG, "📝 onConfirmDelete()")

        val option = state.value.deleting ?: return
        val options = state.value.options ?: return
        if (state.value.busy) return
        mutableState.update { oldState ->
            oldState.copy(
                deleteError = null,
            )
        }
        save(
            options = options.filter { it.id != option.id },
            onSaved = {
                inputState.value = null
                mutableState.update { oldState ->
                    oldState.copy(
                        deleting = null,
                    )
                }
                showFeedback(message = TextResource.Resource(Res.string.payment_option_deleted))
            },
            onFailed = { error ->
                mutableState.update { oldState ->
                    oldState.copy(
                        deleteError = error.toAccountTextResource(),
                    )
                }
            },
        )
    }

    override fun onDismissDelete() {
        logManager.debug(TAG, "📝 onDismissDelete()")

        if (state.value.busy) return
        mutableState.update { oldState ->
            oldState.copy(
                deleting = null,
                deleteError = null,
            )
        }
    }

    override fun onDismissError() {
        logManager.debug(TAG, "📝 onDismissError()")

        mutableState.update { oldState ->
            oldState.copy(
                formError = null,
                orderError = null,
            )
        }
    }

    override fun onFeedbackDismissed() {
        logManager.debug(TAG, "📝 onFeedbackDismissed()")

        feedbackJob?.cancel()
        clearFeedback()
    }

    private fun openForm(option: PaymentOptionDomain) {
        mutableState.update { oldState ->
            oldState.copy(
                formError = null,
            )
        }
        inputState.value = option
        // Saving writes the whole list, and another device may have changed it since it loaded.
        readAgain()
    }

    private fun readAgain() {
        refreshRequests.update { oldState -> oldState + 1 }
    }

    /** The first one is nearly always MB Way, and an IBAN comes next. */
    private fun nextKind(): PaymentOptionKindDomain {
        val hasPhone = state.value.shown.any { it.kind == PaymentOptionKindDomain.MB_WAY }
        return if (hasPhone) PaymentOptionKindDomain.IBAN else PaymentOptionKindDomain.MB_WAY
    }

    private fun changeInput(change: (option: PaymentOptionDomain) -> PaymentOptionDomain) {
        if (state.value.busy) return
        inputState.update { oldState -> oldState?.let(change) }
    }

    /** The server keeps one list for each person, so every change writes all of it. */
    private fun save(
        options: List<PaymentOptionDomain>,
        onSaved: () -> Unit,
        onFailed: (error: AppError) -> Unit,
    ) {
        mutableState.update { oldState ->
            oldState.copy(
                busy = true,
            )
        }
        readAgain()
        launch {
            val result = savePaymentHandlesUseCase(
                handles = PaymentHandlesDomain(userId = params.userId, options = options),
            )
            mutableState.update { oldState ->
                oldState.copy(
                    busy = false,
                )
            }
            when (result) {
                is AppResult.Success -> {
                    mutableState.update { oldState ->
                        oldState.copy(
                            options = result.value.options.toImmutableList(),
                        )
                    }
                    onSaved()
                }
                is AppResult.Failure -> onFailed(result.error)
            }
            readAgain()
        }
    }

    private fun showFeedback(message: TextResource) {
        mutableState.update { oldState ->
            oldState.copy(
                feedback = message,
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
