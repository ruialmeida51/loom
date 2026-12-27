package com.eyther.lumbridge.features.wishlists.presentation.components.bottomsheet

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.ErrorNotice
import com.eyther.lumbridge.core.presentation.components.GroupedSurface
import com.eyther.lumbridge.core.presentation.components.LoomDivider
import com.eyther.lumbridge.core.presentation.components.QuietNote
import com.eyther.lumbridge.core.presentation.components.bottomsheet.FormBottomSheet
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.menu.ChoiceRow
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.core.presentation.resources.calendarMonthText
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
        GroupedSurface {
            ChoiceRow(
                title = stringResource(Res.string.wish_day),
                tag = "birthday_day",
                choices = (1..BirthdayDomain.daysIn(month = birthday.month)).toList(),
                selected = birthday.day,
                label = { day -> day.toString() },
                enabled = !busy,
                onSelected = { day -> onChange(birthday.copy(day = day)) },
            )
            LoomDivider()
            ChoiceRow(
                title = stringResource(Res.string.wish_month),
                tag = "birthday_month",
                choices = (1..MONTHS).toList(),
                selected = birthday.month,
                label = { month ->
                    calendarMonthText(LocalDate(year = 1, month = month, day = 1))
                        .replaceFirstChar { it.uppercase() }
                },
                enabled = !busy,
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
