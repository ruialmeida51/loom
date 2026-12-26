package com.eyther.lumbridge.features.account.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.eyther.lumbridge.core.coroutines.extensions.delayFirstAtLeast
import com.eyther.lumbridge.core.coroutines.stateflow.observeWith
import com.eyther.lumbridge.core.coroutines.stateflow.updateState
import com.eyther.lumbridge.core.domain.AppLanguage
import com.eyther.lumbridge.core.domain.errors.PictureError
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.domain.wrapper.errorOrNull
import com.eyther.lumbridge.core.domain.wrapper.getOrNull
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.features.account.domain.model.PaymentHandlesDomain
import com.eyther.lumbridge.features.account.domain.usecase.GetPaymentHandlesUseCase
import com.eyther.lumbridge.features.account.domain.usecase.GetProfileStreamUseCase
import com.eyther.lumbridge.features.account.domain.usecase.SavePaymentHandlesUseCase
import com.eyther.lumbridge.features.account.domain.usecase.SetProfilePictureUseCase
import com.eyther.lumbridge.features.account.domain.usecase.UpdateNicknameUseCase
import com.eyther.lumbridge.features.account.presentation.mapper.toAccountTextResource
import com.eyther.lumbridge.features.account.presentation.viewmodel.contracts.AccountScreenViewModelContract
import com.eyther.lumbridge.features.account.presentation.viewmodel.contracts.AccountState
import com.eyther.lumbridge.features.admin.domain.usecase.GetAdminAccessUseCase
import com.eyther.lumbridge.features.settings.domain.usecase.GetAppLanguageStreamUseCase
import com.eyther.lumbridge.features.settings.domain.usecase.GetSettingsStreamUseCase
import com.eyther.lumbridge.features.settings.domain.usecase.SetLanguageUseCase
import com.eyther.lumbridge.features.settings.domain.usecase.SetNotificationsUseCase
import com.eyther.lumbridge.features.settings.domain.usecase.SetThemeUseCase
import com.eyther.lumbridge.features.settings.presentation.mapper.toSettingsTextResource
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.update

private const val TAG = "AccountScreenViewModel"

@OptIn(ExperimentalCoroutinesApi::class)
class AccountScreenViewModel(
    private val params: AccountScreenViewModelContract.Params,
    private val getProfileStreamUseCase: GetProfileStreamUseCase,
    private val updateNicknameUseCase: UpdateNicknameUseCase,
    private val getSettingsStreamUseCase: GetSettingsStreamUseCase,
    private val setThemeUseCase: SetThemeUseCase,
    private val getAppLanguageStreamUseCase: GetAppLanguageStreamUseCase,
    private val setLanguageUseCase: SetLanguageUseCase,
    private val setNotificationsUseCase: SetNotificationsUseCase,
    private val setProfilePictureUseCase: SetProfilePictureUseCase,
    private val getPaymentHandlesUseCase: GetPaymentHandlesUseCase,
    private val savePaymentHandlesUseCase: SavePaymentHandlesUseCase,
    private val getAdminAccessUseCase: GetAdminAccessUseCase,
    private val logManager: LogManager,
) : AccountScreenViewModelContract() {
    private data class InnerInputState(
        val nickname: String = "",
        val mbwayPhone: String = "",
        val revolutUsername: String = "",
        val paypalUsername: String = "",
        val iban: String = "",
    )

    private val inputState = MutableStateFlow(InnerInputState())
    private val refreshRequests = MutableStateFlow(0)
    private var paymentDetailsJob: Job? = null
    private val mutableState = MutableStateFlow(AccountState())
        .observeWith(viewModelScope) { state ->
            inputState.updateState(state) { input ->
                copy(
                    nickname = input.nickname,
                    mbwayPhone = input.mbwayPhone,
                    revolutUsername = input.revolutUsername,
                    paypalUsername = input.paypalUsername,
                    iban = input.iban,
                )
            }
        }
        .observeWith(viewModelScope) { state ->
            refreshRequests
                .flatMapLatest {
                    getProfileStreamUseCase(userId = params.userId)
                        .delayFirstAtLeast(
                            enabled = state.value.loading || state.value.refreshing,
                        )
                }
                .updateState(state) { result ->
                    when (result) {
                        is AppResult.Success ->
                            copy(
                                profile = result.value,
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
        .observeWith(viewModelScope) { state ->
            // Without an answer the page stays as it was; the server checks again anyway.
            refreshRequests
                .mapLatest { getAdminAccessUseCase() }
                .updateState(state) { result ->
                    copy(
                        isAdmin = result.getOrNull() ?: isAdmin,
                    )
                }
        }
        .observeWith(viewModelScope) { state ->
            getSettingsStreamUseCase().updateState(state) { preferences ->
                copy(
                    preferences = preferences,
                )
            }
        }
        .observeWith(viewModelScope) { state ->
            getAppLanguageStreamUseCase().updateState(state) { language ->
                copy(
                    language = language,
                )
            }
        }

    override val state = mutableState.asStateFlow()

    override fun onSignOutRequested() {
        logManager.debug(TAG, "📝 onSignOutRequested()")

        if (state.value.busy) return
        mutableState.update { oldState ->
            oldState.copy(
                showSignOutConfirmation = true,
            )
        }
    }

    override fun onSignOutCancelled() {
        logManager.debug(TAG, "📝 onSignOutCancelled()")

        if (state.value.busy) return
        mutableState.update { oldState ->
            oldState.copy(
                showSignOutConfirmation = false,
            )
        }
    }

    override fun onEditNickname() {
        logManager.debug(TAG, "📝 onEditNickname()")

        if (!state.value.canEditNickname) return
        inputState.value = InnerInputState(nickname = state.value.profile?.nickname.orEmpty())
        mutableState.update { oldState ->
            oldState.copy(
                showNickname = true,
                nicknameError = null,
            )
        }
    }

    override fun onNicknameChanged(value: String) {
        logManager.debug(TAG, "📝 onNicknameChanged()")

        if (state.value.busy) return
        inputState.update { oldState ->
            oldState.copy(
                nickname = value,
            )
        }
        mutableState.update { oldState ->
            oldState.copy(
                nicknameError = null,
            )
        }
    }

    override fun onCloseNickname() {
        logManager.debug(TAG, "📝 onCloseNickname()")

        if (state.value.busy) return
        mutableState.update { oldState ->
            oldState.copy(
                showNickname = false,
                nicknameError = null,
            )
        }
    }

    override fun onEditPaymentDetails() {
        logManager.debug(TAG, "📝 onEditPaymentDetails()")

        mutableState.update { oldState ->
            oldState.copy(
                showPaymentDetails = true,
            )
        }
        loadPaymentDetails()
    }

    override fun onRetryPaymentDetails() {
        logManager.debug(TAG, "📝 onRetryPaymentDetails()")

        loadPaymentDetails()
    }

    // Saving writes all of them at once, so nothing can be typed or saved before they are here.
    private fun loadPaymentDetails() {
        mutableState.update { oldState ->
            oldState.copy(
                paymentDetailsReady = false,
                paymentError = null,
            )
        }
        paymentDetailsJob?.cancel()
        paymentDetailsJob = launch {
            val result = getPaymentHandlesUseCase(userIds = listOf(params.userId))
            if (result is AppResult.Success) {
                val handles = result.value.firstOrNull()
                inputState.update { oldState ->
                    oldState.copy(
                        mbwayPhone = handles?.mbwayPhone.orEmpty(),
                        revolutUsername = handles?.revolutUsername.orEmpty(),
                        paypalUsername = handles?.paypalUsername.orEmpty(),
                        iban = handles?.iban.orEmpty(),
                    )
                }
            }
            mutableState.update { oldState ->
                oldState.copy(
                    paymentDetailsReady = result is AppResult.Success,
                    paymentError = result.errorOrNull()?.toAccountTextResource(),
                )
            }
        }
    }

    override fun onMbwayPhoneChanged(value: String) {
        logManager.debug(TAG, "📝 onMbwayPhoneChanged()")

        inputState.update { oldState ->
            oldState.copy(
                mbwayPhone = value,
            )
        }
    }

    override fun onRevolutUsernameChanged(value: String) {
        logManager.debug(TAG, "📝 onRevolutUsernameChanged()")

        inputState.update { oldState ->
            oldState.copy(
                revolutUsername = value,
            )
        }
    }

    override fun onPaypalUsernameChanged(value: String) {
        logManager.debug(TAG, "📝 onPaypalUsernameChanged()")

        inputState.update { oldState ->
            oldState.copy(
                paypalUsername = value,
            )
        }
    }

    override fun onIbanChanged(value: String) {
        logManager.debug(TAG, "📝 onIbanChanged()")

        inputState.update { oldState ->
            oldState.copy(
                iban = value,
            )
        }
    }

    override fun onClosePaymentDetails() {
        logManager.debug(TAG, "📝 onClosePaymentDetails()")

        if (state.value.busy) return
        paymentDetailsJob?.cancel()
        mutableState.update { oldState ->
            oldState.copy(
                showPaymentDetails = false,
            )
        }
    }

    override fun onSavePaymentDetails() {
        logManager.debug(TAG, "📝 onSavePaymentDetails()")

        if (state.value.busy || !state.value.paymentDetailsReady) return
        val input = inputState.value
        mutableState.update { oldState ->
            oldState.copy(
                busy = true,
                paymentError = null,
            )
        }
        launch {
            val result = savePaymentHandlesUseCase(
                handles = PaymentHandlesDomain(
                    userId = params.userId,
                    mbwayPhone = input.mbwayPhone,
                    revolutUsername = input.revolutUsername,
                    paypalUsername = input.paypalUsername,
                    iban = input.iban,
                ),
            )
            mutableState.update { oldState ->
                when (result) {
                    is AppResult.Success ->
                        oldState.copy(
                            busy = false,
                            showPaymentDetails = false,
                        )
                    is AppResult.Failure ->
                        oldState.copy(
                            busy = false,
                            paymentError = result.error.toAccountTextResource(),
                        )
                }
            }
        }
    }

    override fun onSaveNickname() {
        logManager.debug(TAG, "📝 onSaveNickname()")

        if (!state.value.canSaveNickname) return
        val nickname = inputState.value.nickname
        mutableState.update { oldState ->
            oldState.copy(
                busy = true,
                nicknameError = null,
            )
        }
        launch {
            val result = updateNicknameUseCase(userId = params.userId, nickname = nickname)
            mutableState.update { oldState ->
                when (result) {
                    is AppResult.Success ->
                        oldState.copy(
                            profile = result.value,
                            busy = false,
                            showNickname = false,
                        )
                    is AppResult.Failure ->
                        oldState.copy(
                            busy = false,
                            nicknameError = result.error.toAccountTextResource(),
                        )
                }
            }
        }
    }

    override fun onPicturePicked(bytes: ByteArray) {
        logManager.debug(TAG, "📝 onPicturePicked()")

        savePicture(bytes = bytes)
    }

    override fun onRemovePicture() {
        logManager.debug(TAG, "📝 onRemovePicture()")

        savePicture(bytes = null)
    }

    override fun onPictureError(error: PictureError) {
        logManager.debug(TAG, "📝 onPictureError()")

        mutableState.update { oldState ->
            oldState.copy(
                error = error.toAccountTextResource(),
            )
        }
    }

    private fun savePicture(bytes: ByteArray?) {
        if (!state.value.canChangePicture) return
        mutableState.update { oldState ->
            oldState.copy(
                savingPicture = true,
                error = null,
            )
        }
        launch {
            val result = setProfilePictureUseCase(userId = params.userId, bytes = bytes)
            mutableState.update { oldState ->
                oldState.copy(
                    savingPicture = false,
                    error = result.errorOrNull()?.toAccountTextResource(),
                )
            }
        }
    }

    override fun onThemeSelected(value: String) {
        logManager.debug(TAG, "📝 onThemeSelected()")

        launch {
            val result = setThemeUseCase(value)
            mutableState.update { oldState ->
                oldState.copy(
                    error = result.errorOrNull()?.toSettingsTextResource(),
                )
            }
        }
    }

    override fun onLanguageSelected(language: AppLanguage) {
        logManager.debug(TAG, "📝 onLanguageSelected(language($language))")

        launch {
            val result = setLanguageUseCase(language = language)
            mutableState.update { oldState ->
                oldState.copy(
                    error = result.errorOrNull()?.toSettingsTextResource(),
                )
            }
        }
    }

    override fun onNotificationsChanged(enabled: Boolean) {
        logManager.debug(TAG, "📝 onNotificationsChanged(enabled($enabled))")

        if (state.value.busy) return
        mutableState.update { oldState ->
            oldState.copy(
                busy = true,
                error = null,
            )
        }
        launch {
            val result = setNotificationsUseCase(enabled = enabled)
            mutableState.update { oldState ->
                oldState.copy(
                    busy = false,
                    error = result.errorOrNull()?.toSettingsTextResource(),
                )
            }
        }
    }

    override fun onRetry() {
        logManager.debug(TAG, "📝 onRetry()")

        if (state.value.refreshing) return
        mutableState.update { oldState ->
            oldState.copy(
                refreshing = true,
                loadError = null,
            )
        }
        refreshRequests.update { oldState -> oldState + 1 }
    }

    override fun onDismissError() {
        logManager.debug(TAG, "📝 onDismissError()")

        mutableState.update { oldState ->
            oldState.copy(
                error = null,
                loadError = null,
            )
        }
    }
}
