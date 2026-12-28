package com.eyther.lumbridge.app.navigation.page

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import com.eyther.lumbridge.app.navigation.bottomsheet.RegisterPaymentOptionsBottomSheets
import com.eyther.lumbridge.app.navigation.components.FlowScaffold
import com.eyther.lumbridge.app.navigation.model.sheet.PaymentOptionsSheets
import com.eyther.lumbridge.core.presentation.components.bottomsheet.BottomSheetLayout
import com.eyther.lumbridge.core.presentation.components.bottomsheet.HandleBottomSheet
import com.eyther.lumbridge.core.presentation.components.bottomsheet.rememberBottomSheetController
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.viewmodel.rememberHostViewModelStoreOwner
import com.eyther.lumbridge.features.account.presentation.screen.PaymentOptionsScreen
import com.eyther.lumbridge.features.account.presentation.viewmodel.contracts.PaymentOptionsScreenViewModelContract
import com.eyther.lumbridge.shared.entrypoint.generated.resources.Res
import com.eyther.lumbridge.shared.entrypoint.generated.resources.flow_payment_options
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/** How housemates can pay this person back. Reached from You. */
@Composable
internal fun PaymentOptionsPage(userId: String, onBack: () -> Unit) {
    val viewModel: PaymentOptionsScreenViewModelContract = koinViewModel(
        viewModelStoreOwner = rememberHostViewModelStoreOwner(),
    ) {
        parametersOf(PaymentOptionsScreenViewModelContract.Params(userId = userId))
    }
    val state by viewModel.state.platformCollectAsStateOnStart()
    val controller = rememberBottomSheetController()
    RegisterPaymentOptionsBottomSheets(controller = controller, viewModel = viewModel)
    HandleBottomSheet(
        controller = controller,
        sheet = if (state.form != null) PaymentOptionsSheets.Form else null,
    )
    BottomSheetLayout(
        controller = controller,
        dismissEnabled = !state.busy,
        onDismissed = viewModel::onCloseForm,
    ) {
        FlowScaffold(title = stringResource(Res.string.flow_payment_options), onBack = onBack) {
            PaymentOptionsScreen(viewModel = viewModel)
        }
    }
}
