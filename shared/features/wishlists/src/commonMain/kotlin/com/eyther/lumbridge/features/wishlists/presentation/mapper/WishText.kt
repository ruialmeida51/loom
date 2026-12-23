package com.eyther.lumbridge.features.wishlists.presentation.mapper

import androidx.compose.runtime.Composable
import com.eyther.lumbridge.features.expenses.domain.model.toMoney
import com.eyther.lumbridge.features.wishlists.domain.model.BirthdayReminderDomain
import com.eyther.lumbridge.features.wishlists.domain.model.WishDomain
import com.eyther.lumbridge.features.wishlists.generated.resources.Res
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_has_link
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_remind_both
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_remind_off
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_remind_three_days
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_remind_two_weeks
import org.jetbrains.compose.resources.stringResource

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
