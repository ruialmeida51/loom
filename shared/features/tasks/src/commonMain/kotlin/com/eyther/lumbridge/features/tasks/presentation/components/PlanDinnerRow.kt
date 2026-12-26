package com.eyther.lumbridge.features.tasks.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.MemberAvatar
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.theme.LoomTone
import com.eyther.lumbridge.features.dinner.domain.model.DinnerKindDomain
import com.eyther.lumbridge.features.dinner.presentation.mapper.dayDetailText
import com.eyther.lumbridge.features.dinner.presentation.mapper.dayTitleText
import com.eyther.lumbridge.features.tasks.generated.resources.Res
import com.eyther.lumbridge.features.tasks.generated.resources.plan_dinner
import com.eyther.lumbridge.features.tasks.generated.resources.plan_dinner_cooks
import com.eyther.lumbridge.features.tasks.generated.resources.plan_dinner_you_cook
import com.eyther.lumbridge.features.tasks.presentation.model.PlanItemUi
import org.jetbrains.compose.resources.stringResource

private val CookAvatarSize = 28.dp

/** A planned dinner. Its row ends with who cooks or, among several days, with its day. */
@Composable
internal fun PlanDinnerRow(
    dinner: PlanItemUi.Dinner,
    showsDay: Boolean,
    first: Boolean,
    last: Boolean,
    gap: Dp,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val name = dayTitleText(day = dinner.planned)
    PlanGlanceRow(
        modifier = Modifier.testTag("plan_dinner_${dinner.day.date}"),
        glyph = Glyph.CUP,
        tone = LoomTone.PEACH,
        title = if (dinner.planned.kind == DinnerKindDomain.AWAY) {
            name
        } else {
            stringResource(Res.string.plan_dinner, name)
        },
        detail = when {
            dinner.isMine -> stringResource(Res.string.plan_dinner_you_cook)
            dinner.cook != null -> stringResource(Res.string.plan_dinner_cooks, dinner.cook.name)
            else -> dayDetailText(day = dinner.planned).orEmpty()
        },
        first = first,
        last = last,
        gap = gap,
        enabled = enabled,
        onClick = onClick,
    ) {
        when {
            showsDay -> PlanDayLabel(dinner.day.date, dinner.day.daysFromToday)
            dinner.cook != null ->
                MemberAvatar(
                    memberId = dinner.cook.id,
                    name = dinner.cook.name,
                    picturePath = dinner.cook.avatarPath,
                    size = CookAvatarSize,
                )
        }
    }
}
