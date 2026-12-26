package com.eyther.lumbridge.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalUriHandler
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.eyther.lumbridge.app.navigation.components.BusyNavigationGuard
import com.eyther.lumbridge.app.navigation.components.FlowScaffold
import com.eyther.lumbridge.app.navigation.components.ScreenAnalyticsEffect
import com.eyther.lumbridge.app.navigation.model.sheet.AccountSheets
import com.eyther.lumbridge.core.presentation.components.bottomsheet.BottomSheetLayout
import com.eyther.lumbridge.core.presentation.components.bottomsheet.rememberBottomSheetController
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.core.viewmodel.rememberHostViewModelStoreOwner
import com.eyther.lumbridge.features.account.presentation.components.bottomsheet.NicknameBottomSheet
import com.eyther.lumbridge.features.account.presentation.components.bottomsheet.PaymentDetailsBottomSheet
import com.eyther.lumbridge.features.account.presentation.screen.AccountScreen
import com.eyther.lumbridge.features.account.presentation.viewmodel.contracts.AccountScreenViewModelContract
import com.eyther.lumbridge.features.analytics.domain.model.AnalyticsScreenDomain
import com.eyther.lumbridge.features.legal.domain.usecase.GetLegalDocumentsUseCase
import com.eyther.lumbridge.features.settings.domain.model.NotificationPermissionDomain
import com.eyther.lumbridge.features.settings.presentation.screen.NotificationsPrimeScreen
import com.eyther.lumbridge.features.settings.presentation.screen.UsageDataConsentScreen
import com.eyther.lumbridge.features.settings.presentation.viewmodel.contracts.NotificationsPrimeScreenViewModelContract
import com.eyther.lumbridge.features.settings.presentation.viewmodel.contracts.UsageDataConsentScreenViewModelContract
import com.eyther.lumbridge.shared.entrypoint.generated.resources.Res
import com.eyther.lumbridge.shared.entrypoint.generated.resources.flow_you
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun AccountHost(
    viewModel: AccountScreenViewModelContract,
    email: String,
    onBack: () -> Unit,
    onSignOut: () -> Unit,
    onAdmin: () -> Unit,
    signingOut: Boolean = false,
    signOutError: TextResource? = null,
    onSignOutDismissed: () -> Unit = {},
) {
    val sheetViewModelOwner = rememberHostViewModelStoreOwner()
    val state by viewModel.state.platformCollectAsStateOnStart()
    val consentViewModel: UsageDataConsentScreenViewModelContract = koinViewModel(
        viewModelStoreOwner = sheetViewModelOwner,
    )
    val consentState by consentViewModel.state.platformCollectAsStateOnStart()
    val notificationViewModel: NotificationsPrimeScreenViewModelContract = koinViewModel(
        viewModelStoreOwner = sheetViewModelOwner,
    )
    val notificationState by notificationViewModel.state.platformCollectAsStateOnStart()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { notificationViewModel.onResume() }
    ScreenAnalyticsEffect(screen = AnalyticsScreenDomain.ACCOUNT)
    val controller = rememberBottomSheetController()
    val legalDocuments: GetLegalDocumentsUseCase = koinInject()
    val uriHandler = LocalUriHandler.current
    LaunchedEffect(
        state.showNickname,
        state.showPaymentDetails,
        consentState.visible,
        consentState.busy,
        consentState.error,
        notificationState.visible,
        notificationState.busy,
        notificationState.error,
    ) {
        when {
            consentState.visible -> controller.showBottomSheet(AccountSheets.UsageData)
            notificationState.visible -> controller.showBottomSheet(AccountSheets.Notifications)
            state.showNickname -> controller.showBottomSheet(AccountSheets.Nickname)
            state.showPaymentDetails -> controller.showBottomSheet(AccountSheets.PaymentDetails)
            else -> controller.hideBottomSheet()
        }
    }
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
    BottomSheetLayout(
        controller = controller,
        dismissEnabled = !state.busy &&
            !signingOut &&
            !consentState.busy &&
            !notificationState.busy,
        onDismissed = {
            when {
                consentState.visible -> consentViewModel.onDismiss()
                notificationState.visible -> notificationViewModel.onNotNow()
                state.showPaymentDetails -> viewModel.onClosePaymentDetails()
                else -> viewModel.onCloseNickname()
            }
        },
    ) {
        FlowScaffold(
            title = stringResource(Res.string.flow_you),
            onBack = onBack,
            backEnabled = !signingOut,
        ) {
            AccountScreen(
                viewModel = viewModel,
                email = email,
                onSignOut = onSignOut,
                signingOut = signingOut,
                signOutError = signOutError,
                onSignOutDismissed = onSignOutDismissed,
                onUsageData = consentViewModel::onOpen,
                onAdmin = onAdmin,
                onAllowNotifications = notificationViewModel::onOpen,
                notificationsBlocked = notificationState.permission ==
                    NotificationPermissionDomain.DENIED,
                onOpenLegalDocument = { document ->
                    uriHandler.openUri(legalDocuments().url(document = document))
                },
            )
        }
    }
    BusyNavigationGuard(busy = signingOut)
}
