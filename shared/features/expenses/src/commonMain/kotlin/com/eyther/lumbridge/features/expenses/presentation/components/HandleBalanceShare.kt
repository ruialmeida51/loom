package com.eyther.lumbridge.features.expenses.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.eyther.lumbridge.core.presentation.share.rememberTextSharer
import com.eyther.lumbridge.features.expenses.presentation.mapper.balanceShareText
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.BalancesHostState

/** Sends the account's balances once the ViewModel has everything the message needs. */
@Composable
internal fun HandleBalanceShare(state: BalancesHostState, onHandled: () -> Unit) {
    val share = rememberTextSharer()
    LaunchedEffect(state.shareRequest) {
        val request = state.shareRequest ?: return@LaunchedEffect
        state.account?.let { account ->
            share(
                balanceShareText(
                    account = account,
                    names = state.memberNames,
                    balances = state.memberBalances.map {
                        it.member.id to it.balance.money.minorUnits
                    },
                    suggestions = state.suggestions,
                    userId = state.userId,
                    ownHandles = state.ownPaymentHandles,
                    spending = request.spending,
                ),
            )
        }
        onHandled()
    }
}
