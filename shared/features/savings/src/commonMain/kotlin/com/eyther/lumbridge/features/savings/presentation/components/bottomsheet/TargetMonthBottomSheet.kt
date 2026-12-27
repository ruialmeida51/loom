package com.eyther.lumbridge.features.savings.presentation.components.bottomsheet

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import com.eyther.lumbridge.core.presentation.components.CheckCircle
import com.eyther.lumbridge.core.presentation.components.GroupedSurface
import com.eyther.lumbridge.core.presentation.components.LoomDivider
import com.eyther.lumbridge.core.presentation.components.bottomsheet.FormBottomSheet
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.layout.HeadingAction
import com.eyther.lumbridge.core.presentation.resources.calendarMonthText
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.savings.generated.resources.Res
import com.eyther.lumbridge.features.savings.generated.resources.savings_month_clear
import com.eyther.lumbridge.features.savings.generated.resources.savings_month_title
import com.eyther.lumbridge.features.savings.generated.resources.savings_next_year
import com.eyther.lumbridge.features.savings.generated.resources.savings_previous_year
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus
import org.jetbrains.compose.resources.stringResource

private const val MONTHS = 12

/** Picks the month a goal should be ready by. Months already gone are left out. */
@Composable
fun TargetMonthBottomSheet(
    month: LocalDate?,
    today: LocalDate,
    onSelected: (month: LocalDate?) -> Unit,
    onClose: () -> Unit,
) {
    val first = LocalDate(year = today.year, month = today.month, day = 1)
        .plus(1, DateTimeUnit.MONTH)
    var year by rememberSaveable {
        mutableIntStateOf(maxOf((month ?: first).year, first.year))
    }
    val months = (1..MONTHS)
        .map { number -> LocalDate(year = year, month = number, day = 1) }
        .filter { it >= first }
    FormBottomSheet(
        title = stringResource(Res.string.savings_month_title),
        onAction = { onSelected(null) },
        actionLabel = stringResource(Res.string.savings_month_clear),
        onDismiss = onClose,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            HeadingAction(
                glyph = Glyph.CHEVRON_LEFT,
                label = stringResource(Res.string.savings_previous_year),
                enabled = year > first.year,
                onClick = { year -= 1 },
            )
            Text(text = year.toString(), style = MaterialTheme.typography.titleLarge)
            HeadingAction(
                modifier = Modifier.testTag("next_year"),
                glyph = Glyph.CHEVRON_RIGHT,
                label = stringResource(Res.string.savings_next_year),
                onClick = { year += 1 },
            )
        }
        GroupedSurface(modifier = Modifier.selectableGroup()) {
            months.forEachIndexed { index, option ->
                if (index > 0) LoomDivider()
                MonthRow(
                    month = option,
                    selected = option == month,
                    onClick = { onSelected(option) },
                )
            }
        }
    }
}

@Composable
private fun MonthRow(month: LocalDate, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .testTag("month_$month")
            .padding(end = LoomSpacing.content),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CheckCircle(checked = selected, onCheckedChange = null, muted = false)
        Text(text = calendarMonthText(month), style = MaterialTheme.typography.bodyLarge)
    }
}
