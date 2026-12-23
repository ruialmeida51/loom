package com.eyther.lumbridge.features.expenses.presentation.mapper

import androidx.compose.runtime.Composable
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseSplitMethodDomain
import com.eyther.lumbridge.features.expenses.generated.resources.Res
import com.eyther.lumbridge.features.expenses.generated.resources.split_tab_amounts
import com.eyther.lumbridge.features.expenses.generated.resources.split_tab_equal
import com.eyther.lumbridge.features.expenses.generated.resources.split_tab_percentages
import com.eyther.lumbridge.features.expenses.generated.resources.split_tab_shares
import com.eyther.lumbridge.features.expenses.generated.resources.split_title_amounts
import com.eyther.lumbridge.features.expenses.generated.resources.split_title_equal
import com.eyther.lumbridge.features.expenses.generated.resources.split_title_percentages
import com.eyther.lumbridge.features.expenses.generated.resources.split_title_shares
import org.jetbrains.compose.resources.stringResource

/** How a cost is shared, as a full phrase. */
@Composable
internal fun splitMethodTitle(method: ExpenseSplitMethodDomain): String =
    stringResource(
        when (method) {
            ExpenseSplitMethodDomain.EQUAL -> Res.string.split_title_equal
            ExpenseSplitMethodDomain.SHARES -> Res.string.split_title_shares
            ExpenseSplitMethodDomain.AMOUNTS -> Res.string.split_title_amounts
            ExpenseSplitMethodDomain.PERCENTAGES -> Res.string.split_title_percentages
        },
    )

/** The short label for the split sheet's tabs, where four methods share one row. */
@Composable
internal fun splitMethodTabLabel(method: ExpenseSplitMethodDomain): String =
    stringResource(
        when (method) {
            ExpenseSplitMethodDomain.EQUAL -> Res.string.split_tab_equal
            ExpenseSplitMethodDomain.SHARES -> Res.string.split_tab_shares
            ExpenseSplitMethodDomain.AMOUNTS -> Res.string.split_tab_amounts
            ExpenseSplitMethodDomain.PERCENTAGES -> Res.string.split_tab_percentages
        },
    )
