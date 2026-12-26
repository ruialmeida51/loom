package com.eyther.lumbridge.app.navigation.bottomsheet

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import com.eyther.lumbridge.app.navigation.model.sheet.AccountSheets
import com.eyther.lumbridge.core.presentation.components.bottomsheet.BottomSheetController
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.features.account.presentation.components.bottomsheet.NicknameBottomSheet
import com.eyther.lumbridge.features.account.presentation.components.bottomsheet.PaymentDetailsBottomSheet
import com.eyther.lumbridge.features.account.presentation.viewmodel.contracts.AccountScreenViewModelContract
import com.eyther.lumbridge.features.settings.presentation.screen.NotificationsPrimeScreen
import com.eyther.lumbridge.features.settings.presentation.screen.UsageDataConsentScreen
import com.eyther.lumbridge.features.settings.presentation.viewmodel.contracts.NotificationsPrimeScreenViewModelContract
import com.eyther.lumbridge.features.settings.presentation.viewmodel.contracts.UsageDataConsentScreenViewModelContract

/** The nickname, how to be paid, and the two questions about usage data and notifications. */
@Composable
internal fun RegisterAccountBottomSheets(
    controller: BottomSheetController,
    viewModel: AccountScreenViewModelContract,
    consentViewModel: UsageDataConsentScreenViewModelContract,
    notificationViewModel: NotificationsPrimeScreenViewModelContract,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    controller.registerBottomSheet<AccountSheets.Nickname> {
        NicknameBottomSheet(
            nickname = state.nickname,
            error = state.nicknameError,
            busy = state.busy,
            canSave = state.canSaveNickname,
            onChanged = viewModel::onNicknameChanged,
            onSave = viewModel::onSaveNickname,
            onClose = viewModel::onCloseNickname,
        )
    }
    controller.registerBottomSheet<AccountSheets.PaymentDetails> {
        PaymentDetailsBottomSheet(
            mbwayPhone = state.mbwayPhone,
            revolutUsername = state.revolutUsername,
            paypalUsername = state.paypalUsername,
            iban = state.iban,
            ready = state.paymentDetailsReady,
            error = state.paymentError,
            busy = state.busy,
            onMbwayPhone = viewModel::onMbwayPhoneChanged,
            onRevolutUsername = viewModel::onRevolutUsernameChanged,
            onPaypalUsername = viewModel::onPaypalUsernameChanged,
            onIban = viewModel::onIbanChanged,
            onRetry = viewModel::onRetryPaymentDetails,
            onSave = viewModel::onSavePaymentDetails,
            onClose = viewModel::onClosePaymentDetails,
        )
    }
    controller.registerBottomSheet<AccountSheets.UsageData> {
        UsageDataConsentScreen(viewModel = consentViewModel)
    }
    controller.registerBottomSheet<AccountSheets.Notifications> {
        NotificationsPrimeScreen(viewModel = notificationViewModel)
    }
}
