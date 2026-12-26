package com.eyther.lumbridge.features.dinner.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.eyther.lumbridge.core.presentation.components.LoadingRows
import com.eyther.lumbridge.core.presentation.components.LoomSecondaryButton
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.layout.HeadingAction
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.core.presentation.resources.dateRangeText
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.dinner.domain.model.DinnerBookDomain
import com.eyther.lumbridge.features.dinner.domain.model.IngredientDomain
import com.eyther.lumbridge.features.dinner.generated.resources.Res
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_fill
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_next_week
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_previous_week
import com.eyther.lumbridge.features.dinner.presentation.model.DinnerActionUi
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import kotlinx.collections.immutable.ImmutableList
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource

private const val DISABLED_ALPHA = 0.38f

/** The dinners of seven days at a time, further back or further ahead than the first page. */
@Composable
internal fun DinnerWeek(
    book: DinnerBookDomain,
    people: ImmutableList<MemberDomain>,
    userId: String,
    today: LocalDate,
    days: ImmutableList<LocalDate>,
    needs: ImmutableList<IngredientDomain>,
    canGoBack: Boolean,
    canGoAhead: Boolean,
    hasEmptyDays: Boolean,
    listName: String?,
    loading: Boolean,
    acting: DinnerActionUi?,
    loadError: TextResource?,
    actionError: TextResource?,
    onRetry: () -> Unit,
    onDismissError: () -> Unit,
    onWeek: (weeks: Int) -> Unit,
    onAddToList: (ingredients: List<IngredientDomain>) -> Unit,
    onDay: (day: LocalDate) -> Unit,
    onFill: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("dinner_days_content"),
        contentPadding = PaddingValues(LoomSpacing.content),
        verticalArrangement = Arrangement.spacedBy(LoomSpacing.content),
    ) {
        noticeItems(
            loadError = loadError,
            actionError = actionError,
            onRetry = onRetry,
            onDismissError = onDismissError,
        )
        if (loading) item(key = "loading") { LoadingRows() }
        // A failed first load has nothing to plan with.
        if (loading || book.meals.isEmpty()) return@LazyColumn
        item(key = "days") {
            Column(verticalArrangement = Arrangement.spacedBy(LoomSpacing.small)) {
                WeekHeading(
                    first = days.first(),
                    last = days.last(),
                    canGoBack = canGoBack,
                    canGoAhead = canGoAhead,
                    onWeek = onWeek,
                )
                DinnerDays(
                    days = days,
                    book = book,
                    people = people,
                    userId = userId,
                    today = today,
                    onDay = onDay,
                )
            }
        }
        if (needs.isNotEmpty() && listName != null)
            item(key = "needs") {
                NeedsCard(
                    count = needs.size,
                    listName = listName,
                    loading = acting == DinnerActionUi.ADD_TO_LIST,
                    enabled = acting == null,
                    onAdd = { onAddToList(needs) },
                )
            }
        if (hasEmptyDays)
            item(key = "fill_days") {
                LoomSecondaryButton(
                    modifier = Modifier.fillMaxWidth().testTag("fill_days"),
                    text = stringResource(Res.string.dinner_fill),
                    glyph = Glyph.SHUFFLE,
                    loading = acting == DinnerActionUi.FILL_DAYS,
                    enabled = acting == null,
                    onClick = onFill,
                )
            }
    }
}

@Composable
private fun WeekHeading(
    first: LocalDate,
    last: LocalDate,
    canGoBack: Boolean,
    canGoAhead: Boolean,
    onWeek: (weeks: Int) -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            modifier = Modifier.weight(1f).semantics { heading() },
            text = dateRangeText(first = first, last = last),
            style = MaterialTheme.typography.titleMedium,
        )
        HeadingAction(
            modifier = Modifier
                .alpha(if (canGoBack) 1f else DISABLED_ALPHA)
                .testTag("previous_week"),
            glyph = Glyph.CHEVRON_LEFT,
            label = stringResource(Res.string.dinner_previous_week),
            enabled = canGoBack,
            onClick = { onWeek(-1) },
        )
        HeadingAction(
            modifier = Modifier
                .alpha(if (canGoAhead) 1f else DISABLED_ALPHA)
                .testTag("next_week"),
            glyph = Glyph.CHEVRON_RIGHT,
            label = stringResource(Res.string.dinner_next_week),
            enabled = canGoAhead,
            onClick = { onWeek(1) },
        )
    }
}
