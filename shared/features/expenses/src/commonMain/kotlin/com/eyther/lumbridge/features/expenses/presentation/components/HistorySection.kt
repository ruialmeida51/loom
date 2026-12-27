package com.eyther.lumbridge.features.expenses.presentation.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.ui.Modifier
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseDomain
import com.eyther.lumbridge.features.expenses.domain.model.SettlementDomain
import com.eyther.lumbridge.features.expenses.presentation.model.HistoryDayUi
import kotlinx.collections.immutable.ImmutableList
import kotlinx.datetime.LocalDate

/** Ledger records in one card per day they were added. */
internal fun LazyListScope.historySection(
    days: ImmutableList<HistoryDayUi>,
    today: LocalDate?,
    busy: Boolean,
    onOpen: (expense: ExpenseDomain) -> Unit,
    onOpenPayment: (settlement: SettlementDomain) -> Unit,
) {
    days.forEach { group ->
        item(key = "day-${group.day}") {
            HistoryDayTitle(
                modifier = Modifier.padding(top = LoomSpacing.content),
                day = group.day,
                today = today,
            )
        }
        itemsIndexed(group.items, key = { _, item -> item.key }) { index, item ->
            ExpenseHistoryRow(
                item = item,
                first = index == 0,
                last = index == group.items.lastIndex,
                day = group.day,
                today = today,
                onOpen = onOpen,
                onOpenPayment = onOpenPayment,
                enabled = !busy,
            )
        }
    }
}
