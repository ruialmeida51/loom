package com.eyther.lumbridge.core.presentation.components.calendar

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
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
import com.eyther.lumbridge.core.generated.resources.calendar_return_to_today
import com.eyther.lumbridge.core.generated.resources.calendar_show_month
import com.eyther.lumbridge.core.generated.resources.calendar_show_week
import com.eyther.lumbridge.core.generated.resources.calendar_today
import com.eyther.lumbridge.core.presentation.components.GroupedSurface
import com.eyther.lumbridge.core.presentation.components.PillRowAction
import com.eyther.lumbridge.core.presentation.components.calendar.model.CalendarDayUi
import com.eyther.lumbridge.core.presentation.components.calendar.model.CalendarMarkUi
import com.eyther.lumbridge.core.presentation.components.calendar.model.CalendarUi
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.core.presentation.resources.dateRangeText
import com.eyther.lumbridge.core.presentation.resources.monthYearText
import com.eyther.lumbridge.core.presentation.resources.shortWeekdayText
import com.eyther.lumbridge.core.presentation.resources.weekdayDateText
import com.eyther.lumbridge.core.presentation.theme.LoomColors
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource

private val DayDisc = 36.dp
private val DotSize = 5.dp
private val LabelTextSize = 17.sp
private val DayTextSize = 15.sp
private val TodayRingWidth = 1.dp
private val SwipeDistance = 48.dp
private const val OUT_OF_MONTH_ALPHA = 0.7f
private const val HALF_TURN = 180f

/**
 * A week that opens into a month. The label says which of the two is on show, because the arrows
 * and a sideways swipe move by whatever that is. They only look around; choosing a day is a tap.
 */
@Composable
fun CalendarCard(
    calendar: CalendarUi,
    onDay: (date: LocalDate) -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    GroupedSurface(modifier = modifier.testTag("calendar")) {
        Column(
            modifier = Modifier
                .horizontalSwipe(onPrevious = onPrevious, onNext = onNext)
                .padding(horizontal = LoomSpacing.small, vertical = LoomSpacing.extraSmall)
                .animateContentSize(),
        ) {
            CalendarHeader(calendar = calendar, onPrevious = onPrevious, onNext = onNext)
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

/**
 * The way back to today, when another day is chosen or today is out of sight, and the switch
 * between week and month.
 */
@Composable
fun CalendarActions(
    expanded: Boolean,
    showsReturnToToday: Boolean,
    onReturnToToday: () -> Unit,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val turn by animateFloatAsState(if (expanded) HALF_TURN else 0f)
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (showsReturnToToday)
            PillRowAction(
                modifier = Modifier.testTag("calendar_today"),
                label = stringResource(Res.string.calendar_return_to_today),
                onClick = onReturnToToday,
            )
        Spacer(Modifier.weight(1f))
        PillRowAction(
            modifier = Modifier.testTag("calendar_toggle"),
            label = stringResource(
                if (expanded) Res.string.calendar_show_week else Res.string.calendar_show_month,
            ),
            glyph = Glyph.CHEVRON_DOWN,
            glyphRotation = { turn },
            onClick = onToggle,
        )
    }
}

@Composable
private fun CalendarHeader(calendar: CalendarUi, onPrevious: () -> Unit, onNext: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        CalendarArrow(
            tag = "calendar_previous",
            label = stringResource(
                if (calendar.expanded) Res.string.calendar_previous_month
                else Res.string.calendar_previous_week,
            ),
            rotation = HALF_TURN,
            onClick = onPrevious,
        )
        Text(
            modifier = Modifier.weight(1f).testTag("calendar_label"),
            text = if (calendar.expanded) {
                monthYearText(calendar.anchor)
            } else {
                dateRangeText(
                    first = calendar.weeks.first().first().date,
                    last = calendar.weeks.first().last().date,
                )
            },
            style = MaterialTheme.typography.titleLarge,
            fontSize = LabelTextSize,
            textAlign = TextAlign.Center,
        )
        CalendarArrow(
            tag = "calendar_next",
            label = stringResource(
                if (calendar.expanded) Res.string.calendar_next_month
                else Res.string.calendar_next_week,
            ),
            rotation = 0f,
            onClick = onNext,
        )
    }
}

@Composable
private fun CalendarArrow(tag: String, label: String, rotation: Float, onClick: () -> Unit) {
    IconButton(
        modifier = Modifier.testTag(tag).semantics { contentDescription = label },
        onClick = onClick,
    ) {
        LoomIcon(
            modifier = Modifier.size(20.dp).rotate(rotation),
            glyph = Glyph.CHEVRON_RIGHT,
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
        if (day.marks.isEmpty()) null else stringResource(Res.string.calendar_has_plans),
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
            day.marks.forEach { mark ->
                Box(
                    Modifier
                        .size(DotSize)
                        .background(color = markColor(mark), shape = CircleShape),
                )
            }
        }
    }
}

@Composable
private fun markColor(mark: CalendarMarkUi): Color =
    when (mark) {
        is CalendarMarkUi.Kind -> LoomColors.tone(mark.tone).content
        is CalendarMarkUi.Person -> LoomColors.member(mark.memberId)
        is CalendarMarkUi.Other -> MaterialTheme.colorScheme.onSurfaceVariant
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
