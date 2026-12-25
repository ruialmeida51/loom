package com.eyther.lumbridge.app.navigation.page

import androidx.compose.runtime.Composable
import com.eyther.lumbridge.app.navigation.components.FlowScaffold
import com.eyther.lumbridge.core.viewmodel.rememberHostViewModelStoreOwner
import com.eyther.lumbridge.features.admin.presentation.screen.AdminScreen
import com.eyther.lumbridge.features.admin.presentation.viewmodel.contracts.AdminScreenViewModelContract
import com.eyther.lumbridge.shared.entrypoint.generated.resources.Res
import com.eyther.lumbridge.shared.entrypoint.generated.resources.flow_admin
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/** Loom's own numbers, for its administrators. Reached from You, only when the server allows it. */
@Composable
internal fun AdminPage(onBack: () -> Unit) {
    val viewModel: AdminScreenViewModelContract = koinViewModel(
        viewModelStoreOwner = rememberHostViewModelStoreOwner(),
    )
    FlowScaffold(title = stringResource(Res.string.flow_admin), onBack = onBack) {
        AdminScreen(viewModel = viewModel)
    }
}
