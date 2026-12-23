package com.eyther.lumbridge.features.wishlists.presentation.mapper

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import com.eyther.lumbridge.features.expenses.domain.model.MoneyDomain
import com.eyther.lumbridge.features.wishlists.domain.model.BirthdayReminderDomain
import com.eyther.lumbridge.features.wishlists.domain.model.WishDomain
import com.eyther.lumbridge.features.wishlists.generated.resources.Res
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_and
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_has_link
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_remind_both
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_remind_off
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_remind_three_days
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_remind_two_weeks
import org.jetbrains.compose.resources.stringResource

internal fun Long.toMoney(currency: String): MoneyDomain =
    MoneyDomain(minorUnits = this, currency = currency)

/** What there is to know about a wish besides its name: "€45, has a link". */
@Composable
internal fun wishDetailText(wish: WishDomain, currency: String): String? =
    listOfNotNull(
        wish.priceMinor?.toMoney(currency = currency)?.formattedShort(),
        wish.detail.ifEmpty { null },
        if (wish.link.isEmpty()) null else stringResource(Res.string.wish_has_link),
    )
        .joinToString()
        .ifEmpty { null }

/** "Alex", "Alex and Sam" or "Alex, Sam and Rita". */
@Composable
internal fun namesText(names: List<String>): String =
    if (names.size < 2) names.firstOrNull().orEmpty()
    else stringResource(Res.string.wish_and, names.dropLast(1).joinToString(), names.last())

@Composable
internal fun BirthdayReminderDomain.text(): String =
    stringResource(
        when (this) {
            BirthdayReminderDomain.BOTH -> Res.string.wish_remind_both
            BirthdayReminderDomain.TWO_WEEKS -> Res.string.wish_remind_two_weeks
            BirthdayReminderDomain.THREE_DAYS -> Res.string.wish_remind_three_days
            BirthdayReminderDomain.OFF -> Res.string.wish_remind_off
        },
    )
