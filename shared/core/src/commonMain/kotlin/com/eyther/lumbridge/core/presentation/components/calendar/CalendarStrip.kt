package com.eyther.lumbridge.core.presentation.components.calendar

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eyther.lumbridge.core.generated.resources.Res
import com.eyther.lumbridge.core.generated.resources.calendar_has_plans
import com.eyther.lumbridge.core.generated.resources.calendar_next_month
import com.eyther.lumbridge.core.generated.resources.calendar_next_week
import com.eyther.lumbridge.core.generated.resources.calendar_previous_month
import com.eyther.lumbridge.core.generated.resources.calendar_previous_week
import com.eyther.lumbridge.core.generated.resources.calendar_show_month
import com.eyther.lumbridge.core.generated.resources.calendar_show_week
import com.eyther.lumbridge.core.generated.resources.calendar_today
import com.eyther.lumbridge.core.presentation.components.HeaderLink
import com.eyther.lumbridge.core.presentation.components.SelectorButton
import com.eyther.lumbridge.core.presentation.components.calendar.model.CalendarDayUi
import com.eyther.lumbridge.core.presentation.components.calendar.model.CalendarUi
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.core.presentation.resources.calendarMonthText
import com.eyther.lumbridge.core.presentation.resources.monthYearText
import com.eyther.lumbridge.core.presentation.resources.shortWeekdayText
import com.eyther.lumbridge.core.presentation.resources.weekdayDateText
import com.eyther.lumbridge.core.presentation.theme.LoomColors
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource

private val DayDisc = 36.dp
private val DotSize = 5.dp
private val DayTextSize = 15.sp
private val TodayRingWidth = 1.dp
private val SwipeDistance = 48.dp
private const val OUT_OF_MONTH_ALPHA = 0.7f
private const val HALF_TURN = 180f

/**
 * A week that opens into a month from the month's name. A sideways swipe moves by whichever is on
 * show, and so do the arrows of the open month; they only look around, choosing a day is a tap.
 * [showsReturnToToday] offers the way back. [trailing] ends the line with the month's name.
 */
@Composable
fun CalendarStrip(
    calendar: CalendarUi,
    onDay: (date: LocalDate) -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onToggle: () -> Unit,
    showsReturnToToday: Boolean,
    onReturnToToday: () -> Unit,
    modifier: Modifier = Modifier,
    trailing: @Composable () -> Unit = {},
) {
    Column(modifier = modifier.testTag("calendar")) {
        CalendarHeader(
            calendar = calendar,
            onPrevious = onPrevious,
            onNext = onNext,
            onToggle = onToggle,
            showsReturnToToday = showsReturnToToday,
            onReturnToToday = onReturnToToday,
            trailing = trailing,
        )
        Column(
            modifier = Modifier
                .horizontalSwipe(onPrevious = onPrevious, onNext = onNext)
                .movesByAction(
                    calendar = calendar,
                    onPrevious = onPrevious,
                    onNext = onNext,
                )
                .animateContentSize(),
        ) {
            // Every day announces its full date, so the column names would only repeat it.
            Row(Modifier.fillMaxWidth().clearAndSetSemantics {}) {
                calendar.weeks.first().forEach { day ->
                    Text(
                        modifier = Modifier.weight(1f).padding(bottom = LoomSpacing.extraSmall),
                        text = shortWeekdayText(day.date.dayOfWeek),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                    )
                }
            }
            calendar.weeks.forEach { week ->
                Row(Modifier.fillMaxWidth()) {
                    week.forEach { day ->
                        CalendarDay(
                            modifier = Modifier.weight(1f),
                            day = day,
                            faded = calendar.expanded && !day.inMonth,
                            onClick = { onDay(day.date) },
                        )
                    }
                }
            }
        }
    }
}

/** The arrows only come with the month: a week is a swipe away, and the line is short. */
@Composable
private fun CalendarHeader(
    calendar: CalendarUi,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onToggle: () -> Unit,
    showsReturnToToday: Boolean,
    onReturnToToday: () -> Unit,
    trailing: @Composable () -> Unit,
) {
    val toggleLabel = stringResource(
        if (calendar.expanded) Res.string.calendar_show_week else Res.string.calendar_show_month,
    )
    Row(verticalAlignment = Alignment.CenterVertically) {
        Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
            SelectorButton(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .testTag("calendar_toggle")
                    .semantics { stateDescription = toggleLabel },
                text = calendarLabel(calendar),
                color = MaterialTheme.colorScheme.primary,
                textStyle = MaterialTheme.typography.titleMedium,
                expanded = calendar.expanded,
                onClick = onToggle,
            )
            when {
                calendar.expanded -> {
                    CalendarArrow(
                        tag = "calendar_previous",
                        label = stringResource(Res.string.calendar_previous_month),
                        rotation = HALF_TURN,
                        onClick = onPrevious,
                    )
                    CalendarArrow(
                        tag = "calendar_next",
                        label = stringResource(Res.string.calendar_next_month),
                        rotation = 0f,
                        onClick = onNext,
                    )
                }
                showsReturnToToday ->
                    HeaderLink(
                        modifier = Modifier.testTag("calendar_today"),
                        text = stringResource(Res.string.calendar_today),
                        onClick = onReturnToToday,
                    )
            }
        }
        trailing()
    }
}

/** The month on show, with its year when it is not this one's. */
@Composable
private fun calendarLabel(calendar: CalendarUi): String =
    if (calendar.anchor.year == calendar.today.year) calendarMonthText(calendar.anchor)
    else monthYearText(calendar.anchor)

@Composable
private fun CalendarArrow(tag: String, label: String, rotation: Float, onClick: () -> Unit) {
    IconButton(
        modifier = Modifier.testTag(tag).semantics { contentDescription = label },
        onClick = onClick,
    ) {
        LoomIcon(
            modifier = Modifier.size(20.dp).rotate(rotation),
            glyph = Glyph.CHEVRON_RIGHT,
            tint = MaterialTheme.colorScheme.primary,
            decorative = true,
        )
    }
}

/** Today is a thin ring and the chosen day a solid disc; when they meet, the disc wins. */
@Composable
private fun CalendarDay(
    day: CalendarDayUi,
    faded: Boolean,
    onClick: () -> Unit,
    modifier: Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val description = listOfNotNull(
        weekdayDateText(day.date),
        if (day.today) stringResource(Res.string.calendar_today) else null,
        if (day.dots == 0) null else stringResource(Res.string.calendar_has_plans),
    )
        .joinToString()
    Column(
        modifier = modifier
            .testTag("calendar_day_${day.date}")
            .selectable(
                selected = day.selected,
                interactionSource = null,
                indication = null,
                onClick = onClick,
            )
            .clearAndSetSemantics {
                contentDescription = description
                selected = day.selected
                role = Role.Button
                onClick {
                    onClick()
                    true
                }
            }
            .padding(vertical = 3.dp)
            .alpha(if (faded) OUT_OF_MONTH_ALPHA else 1f),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Box(
            modifier = Modifier
                .sizeIn(minWidth = DayDisc, minHeight = DayDisc)
                .then(
                    when {
                        day.selected -> Modifier.background(LoomColors.action, CircleShape)
                        day.today -> Modifier.border(TodayRingWidth, colors.primary, CircleShape)
                        else -> Modifier
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = day.date.day.toString(),
                style = MaterialTheme.typography.labelLarge,
                fontSize = DayTextSize,
                fontWeight = if (day.selected || day.today) FontWeight.SemiBold
                else FontWeight.Medium,
                color = when {
                    day.selected -> LoomColors.onAction
                    faded -> colors.onSurfaceVariant
                    else -> colors.onSurface
                },
            )
        }
        Row(
            modifier = Modifier.height(DotSize),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            repeat(day.dots) {
                Box(
                    Modifier
                        .size(DotSize)
                        .background(MaterialTheme.colorScheme.onSurfaceVariant, CircleShape),
                )
            }
        }
    }
}

/** What a swipe does, for whoever cannot swipe. */
@Composable
private fun Modifier.movesByAction(
    calendar: CalendarUi,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
): Modifier {
    val previous = stringResource(
        if (calendar.expanded) Res.string.calendar_previous_month
        else Res.string.calendar_previous_week,
    )
    val next = stringResource(
        if (calendar.expanded) Res.string.calendar_next_month
        else Res.string.calendar_next_week,
    )
    val name = calendarLabel(calendar)
    return semantics {
        contentDescription = name
        customActions = listOf(
            CustomAccessibilityAction(previous) {
                onPrevious()
                true
            },
            CustomAccessibilityAction(next) {
                onNext()
                true
            },
        )
    }
}

private fun Modifier.horizontalSwipe(onPrevious: () -> Unit, onNext: () -> Unit): Modifier =
    composed {
        val previous by rememberUpdatedState(onPrevious)
        val next by rememberUpdatedState(onNext)
        pointerInput(Unit) {
            var distance = 0f
            detectHorizontalDragGestures(
                onDragStart = { distance = 0f },
                onHorizontalDrag = { change, amount ->
                    change.consume()
                    distance += amount
                },
                onDragEnd = {
                    when {
                        distance > SwipeDistance.toPx() -> previous()
                        distance < -SwipeDistance.toPx() -> next()
                    }
                },
            )
        }
    }
