package com.eyther.lumbridge.features.wishlists.presentation.components.bottomsheet

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.ErrorNotice
import com.eyther.lumbridge.core.presentation.components.PickerField
import com.eyther.lumbridge.core.presentation.components.QuietNote
import com.eyther.lumbridge.core.presentation.components.bottomsheet.FormBottomSheet
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.menu.LoomMenu
import com.eyther.lumbridge.core.presentation.components.menu.LoomMenuItem
import com.eyther.lumbridge.core.presentation.components.menu.rememberActionMenuState
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.core.presentation.resources.calendarMonthText
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.wishlists.domain.model.BirthdayDomain
import com.eyther.lumbridge.features.wishlists.generated.resources.Res
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_birthday_text
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_birthday_title
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_day
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_month
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource

private const val MONTHS = 12

@Composable
fun BirthdayBottomSheet(
    birthday: BirthdayDomain,
    busy: Boolean,
    error: TextResource?,
    onChange: (birthday: BirthdayDomain) -> Unit,
    onSave: () -> Unit,
    onClose: () -> Unit,
    onDismissError: () -> Unit,
) {
    FormBottomSheet(
        title = stringResource(Res.string.wish_birthday_title),
        onAction = onSave,
        onDismiss = onClose,
        busy = busy,
        actionModifier = Modifier.testTag("save_birthday"),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium)) {
            NumberField(
                modifier = Modifier.weight(1f).testTag("birthday_day"),
                label = stringResource(Res.string.wish_day),
                options = (1..BirthdayDomain.daysIn(month = birthday.month)).toList(),
                selected = birthday.day,
                enabled = !busy,
                text = { it.toString() },
                onSelected = { onChange(birthday.copy(day = it)) },
            )
            NumberField(
                modifier = Modifier.weight(2f).testTag("birthday_month"),
                label = stringResource(Res.string.wish_month),
                options = (1..MONTHS).toList(),
                selected = birthday.month,
                enabled = !busy,
                text = { month ->
                    calendarMonthText(LocalDate(year = 1, month = month, day = 1))
                        .replaceFirstChar { it.uppercase() }
                },
                onSelected = { month ->
                    // The 31st doesn't exist everywhere; the last day of that month does.
                    val day = minOf(birthday.day, BirthdayDomain.daysIn(month = month))
                    onChange(BirthdayDomain(month = month, day = day))
                },
            )
        }
        QuietNote(glyph = Glyph.LOCK, text = stringResource(Res.string.wish_birthday_text))
        error?.let { ErrorNotice(message = it, onDismiss = onDismissError) }
    }
}

@Composable
private fun NumberField(
    label: String,
    options: List<Int>,
    selected: Int,
    enabled: Boolean,
    text: @Composable (option: Int) -> String,
    onSelected: (option: Int) -> Unit,
    modifier: Modifier,
) {
    val menu = rememberActionMenuState()
    PickerField(
        modifier = modifier,
        label = label,
        value = text(selected),
        enabled = enabled,
        onClick = menu::show,
        menu = {
            LoomMenu(expanded = menu.expanded, onDismiss = menu::dismiss) {
                options.forEach { option ->
                    LoomMenuItem(
                        text = text(option),
                        selected = option == selected,
                        onClick = {
                            menu.dismiss()
                            onSelected(option)
                        },
                    )
                }
            }
        },
    )
}
