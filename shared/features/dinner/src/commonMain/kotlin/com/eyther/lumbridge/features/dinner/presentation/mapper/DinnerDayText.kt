package com.eyther.lumbridge.features.dinner.presentation.mapper

import androidx.compose.runtime.Composable
import com.eyther.lumbridge.features.dinner.domain.model.DinnerDayDomain
import com.eyther.lumbridge.features.dinner.domain.model.DinnerKindDomain
import com.eyther.lumbridge.features.dinner.generated.resources.Res
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_away
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_leftovers
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_nobody_cooks
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_nobody_home
import org.jetbrains.compose.resources.stringResource

/** The name of a planned day: its meal, its leftovers, or that everyone is out. */
@Composable
fun dayTitleText(day: DinnerDayDomain): String =
    when (day.kind) {
        DinnerKindDomain.LEFTOVERS ->
            day.title.ifEmpty { stringResource(Res.string.dinner_leftovers) }
        DinnerKindDomain.AWAY -> stringResource(Res.string.dinner_away)
        DinnerKindDomain.MEAL, null -> day.title
    }

/** What there is to say when nobody cooks; null for a meal. */
@Composable
fun dayDetailText(day: DinnerDayDomain): String? =
    when (day.kind) {
        DinnerKindDomain.LEFTOVERS -> stringResource(Res.string.dinner_nobody_cooks)
        DinnerKindDomain.AWAY ->
            day.title.ifEmpty { stringResource(Res.string.dinner_nobody_home) }
        DinnerKindDomain.MEAL, null -> null
    }
