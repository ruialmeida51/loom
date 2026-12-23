package com.eyther.lumbridge.features.savings.presentation.components.bottomsheet

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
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
import com.eyther.lumbridge.core.presentation.components.PillChip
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
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource

private const val MONTHS = 12
private const val COLUMNS = 3

/** Picks the month a goal should be ready by. Months already gone can't be picked. */
@Composable
fun TargetMonthBottomSheet(
    month: LocalDate?,
    today: LocalDate,
    onSelected: (month: LocalDate?) -> Unit,
    onClose: () -> Unit,
) {
    var year by rememberSaveable { mutableIntStateOf((month ?: today).year) }
    val current = LocalDate(year = today.year, month = today.month, day = 1)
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
                enabled = year > today.year,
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
        (1..MONTHS).chunked(COLUMNS).forEach { line ->
            Row(horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small)) {
                line.forEach { number ->
                    val option = LocalDate(year = year, month = number, day = 1)
                    PillChip(
                        modifier = Modifier.weight(1f).testTag("month_$option"),
                        text = calendarMonthText(option),
                        selected = option == month,
                        role = Role.RadioButton,
                        enabled = option > current,
                        onClick = { onSelected(option) },
                    )
                }
            }
        }
    }
}
