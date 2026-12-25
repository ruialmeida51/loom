package com.eyther.lumbridge.app.navigation.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.eyther.lumbridge.app.navigation.model.PortalDestination
import com.eyther.lumbridge.core.navigation.model.Navigator
import com.eyther.lumbridge.navigation.presentation.viewmodel.contracts.PortalHostViewModelContract.RedirectTo

/** Closes what covers the household. The portal and its preview share it. */
@Composable
internal fun HandlePortalRedirects(
    redirectTo: RedirectTo?,
    navigator: Navigator,
    onRedirectHandled: () -> Unit,
) {
    LaunchedEffect(redirectTo) {
        when (redirectTo) {
            is RedirectTo.Household -> {
                navigator.navigateAndPopTo(PortalDestination.Household)
                onRedirectHandled()
            }
            null -> Unit
        }
    }
}
