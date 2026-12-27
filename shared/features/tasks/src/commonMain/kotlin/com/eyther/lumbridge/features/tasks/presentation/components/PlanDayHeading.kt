package com.eyther.lumbridge.features.tasks.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.GroupHeading
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.dinner.presentation.mapper.dayTitleText
import com.eyther.lumbridge.features.tasks.generated.resources.Res
import com.eyther.lumbridge.features.tasks.generated.resources.plan_dinner_cooks
import com.eyther.lumbridge.features.tasks.generated.resources.plan_dinner_you_cook
import com.eyther.lumbridge.features.tasks.presentation.model.PlanGroupUi
import com.eyther.lumbridge.features.tasks.presentation.model.PlanItemUi
import org.jetbrains.compose.resources.stringResource

private val GlanceLineHeight = 32.dp
private val GlanceGlyphSize = 16.dp
private const val DISABLED_ALPHA = 0.5f

/**
 * A day of the plan, with what there is to know about it in a quiet line each. They only open the
 * page they come from and, without [enabled], while chores are being chosen, not even that.
 */
@Composable
internal fun PlanDayHeading(
    group: PlanGroupUi,
    enabled: Boolean,
    onDinner: () -> Unit,
    onBills: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        GroupHeading(
            text = planDayText(date = group.day.date, daysFromToday = group.day.daysFromToday),
        )
        group.glances.forEach { glance ->
            when (glance) {
                is PlanItemUi.Dinner ->
                    GlanceLine(
                        modifier = Modifier.testTag("plan_dinner_${glance.day.date}"),
                        glyph = Glyph.CUP,
                        text = dinnerText(dinner = glance),
                        enabled = enabled,
                        onClick = onDinner,
                    )
                is PlanItemUi.Bill ->
                    GlanceLine(
                        modifier = Modifier.testTag("plan_bill_${glance.title}"),
                        glyph = Glyph.BOLT,
                        text = listOf(glance.title, glance.amount).joinToString(),
                        enabled = enabled,
                        onClick = onBills,
                    )
            }
        }
    }
}

@Composable
private fun GlanceLine(
    glyph: Glyph,
    text: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(MaterialTheme.shapes.extraSmall)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .heightIn(min = GlanceLineHeight)
            .padding(horizontal = LoomSpacing.extraSmall)
            .alpha(if (enabled) 1f else DISABLED_ALPHA),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small),
    ) {
        LoomIcon(
            modifier = Modifier.size(GlanceGlyphSize),
            glyph = glyph,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            decorative = true,
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun dinnerText(dinner: PlanItemUi.Dinner): String {
    val name = dayTitleText(day = dinner.planned)
    return when {
        dinner.isMine -> stringResource(Res.string.plan_dinner_you_cook, name)
        dinner.cook != null -> stringResource(Res.string.plan_dinner_cooks, name, dinner.cook.name)
        else -> name
    }
}
