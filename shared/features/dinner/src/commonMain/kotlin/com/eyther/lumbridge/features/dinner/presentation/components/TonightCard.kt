package com.eyther.lumbridge.features.dinner.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.IconTile
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.components.LoomCard
import com.eyther.lumbridge.core.presentation.components.LoomTonalButton
import com.eyther.lumbridge.core.presentation.components.MemberAvatar
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.layout.HeadingAction
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.core.presentation.theme.LoomTone
import com.eyther.lumbridge.features.dinner.domain.model.DinnerBookDomain
import com.eyther.lumbridge.features.dinner.domain.model.DinnerDayDomain
import com.eyther.lumbridge.features.dinner.domain.model.DinnerKindDomain
import com.eyther.lumbridge.features.dinner.domain.model.MealDomain
import com.eyther.lumbridge.features.dinner.generated.resources.Res
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_change
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_choose
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_cook_this
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_empty_meals
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_how_about
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_open_recipe
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_pick_instead
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_shuffle
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_tonight
import com.eyther.lumbridge.features.dinner.presentation.mapper.dayDetailText
import com.eyther.lumbridge.features.dinner.presentation.mapper.dayTitleText
import com.eyther.lumbridge.features.dinner.presentation.mapper.favouriteText
import com.eyther.lumbridge.features.dinner.presentation.mapper.mealSummaryText
import com.eyther.lumbridge.features.dinner.presentation.mapper.toCookText
import com.eyther.lumbridge.features.dinner.presentation.model.DinnerActionUi
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import kotlinx.collections.immutable.ImmutableList
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource

private val TonightPictureWidth = 124.dp
private val FanAvatarSize = 24.dp
private val NoMealTileSize = 48.dp

/** What is for dinner tonight, or something to cook when nobody has said yet. */
@Composable
internal fun TonightCard(
    tonight: DinnerDayDomain?,
    meal: MealDomain?,
    book: DinnerBookDomain,
    people: ImmutableList<MemberDomain>,
    userId: String,
    today: LocalDate,
    acting: DinnerActionUi?,
    onCook: () -> Unit,
    onShuffle: () -> Unit,
    onChange: () -> Unit,
    onMeal: (mealKey: String) -> Unit,
) {
    if (meal == null) {
        NoMealTonight(tonight = tonight, onChange = onChange)
        return
    }
    LoomCard(
        modifier = Modifier.testTag("tonight_card"),
        onClick = { onMeal(meal.key) },
        contentPadding = PaddingValues(),
    ) {
        Row(Modifier.height(IntrinsicSize.Min)) {
            MealPicture(
                modifier = Modifier.width(TonightPictureWidth).fillMaxHeight(),
                mealKey = meal.key,
            )
            TonightMeal(
                modifier = Modifier.weight(1f),
                tonight = tonight,
                meal = meal,
                book = book,
                people = people,
                userId = userId,
                today = today,
            )
        }
        // Large text sends the second button to a line of its own.
        FlowRow(
            modifier = Modifier.padding(
                start = LoomSpacing.content,
                end = LoomSpacing.content,
                bottom = LoomSpacing.content,
            ),
            // The shuffle icon brings its own room on both sides.
            horizontalArrangement = Arrangement.spacedBy(
                if (tonight == null) 0.dp else LoomSpacing.small,
            ),
            verticalArrangement = Arrangement.spacedBy(LoomSpacing.small),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            if (tonight == null) {
                LoomButton(
                    modifier = Modifier.weight(1f).testTag("cook_this"),
                    text = stringResource(Res.string.dinner_cook_this),
                    loading = acting == DinnerActionUi.COOK,
                    enabled = acting == null,
                    onClick = onCook,
                )
                HeadingAction(
                    modifier = Modifier.testTag("shuffle_meal"),
                    glyph = Glyph.SHUFFLE,
                    label = stringResource(Res.string.dinner_shuffle),
                    enabled = acting == null,
                    onClick = onShuffle,
                )
            } else {
                LoomButton(
                    modifier = Modifier.weight(1f).testTag("tonight_recipe"),
                    text = stringResource(Res.string.dinner_open_recipe),
                    onClick = { onMeal(meal.key) },
                )
            }
            LoomTonalButton(
                modifier = Modifier.testTag("change_tonight"),
                text = stringResource(
                    if (tonight == null) Res.string.dinner_choose else Res.string.dinner_change,
                ),
                enabled = acting == null,
                onClick = onChange,
            )
        }
    }
}

@Composable
private fun TonightMeal(
    tonight: DinnerDayDomain?,
    meal: MealDomain,
    book: DinnerBookDomain,
    people: ImmutableList<MemberDomain>,
    userId: String,
    today: LocalDate,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(
            start = LoomSpacing.medium,
            top = LoomSpacing.content,
            end = LoomSpacing.content,
        ),
        verticalArrangement = Arrangement.spacedBy(LoomSpacing.extraSmall),
    ) {
        TonightLabel(
            text = stringResource(
                if (tonight == null) Res.string.dinner_how_about else Res.string.dinner_tonight,
            ),
        )
        Text(
            modifier = Modifier.testTag("tonight_meal"),
            text = meal.name,
            style = MaterialTheme.typography.titleLarge,
        )
        Text(
            text = if (tonight == null) mealSummaryText(meal = meal, book = book, today = today)
            else toCookText(planned = tonight, meal = meal, people = people, userId = userId),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FavouriteLine(meal = meal, people = people, userId = userId)
    }
}

@Composable
private fun TonightLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun FavouriteLine(
    meal: MealDomain,
    people: ImmutableList<MemberDomain>,
    userId: String,
) {
    val fans = people.filter { it.id in meal.lovedBy }
    val text = favouriteText(fans = fans, peopleCount = people.size, userId = userId) ?: return
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small),
    ) {
        val fan = fans.first()
        MemberAvatar(
            memberId = fan.id,
            name = fan.name,
            picturePath = fan.avatarPath,
            size = FanAvatarSize,
        )
        Text(text = text, style = MaterialTheme.typography.titleSmall)
    }
}

/** Leftovers, a night away, or a planned meal somebody has deleted since. */
@Composable
private fun NoMealTonight(tonight: DinnerDayDomain?, onChange: () -> Unit) {
    LoomCard {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
        ) {
            IconTile(
                size = NoMealTileSize,
                glyph = if (tonight?.kind == DinnerKindDomain.AWAY) Glyph.HOUSEHOLD else Glyph.CUP,
                tone = LoomTone.PEACH,
            )
            Column {
                TonightLabel(text = stringResource(Res.string.dinner_tonight))
                Text(
                    text = tonight?.let { dayTitleText(day = it) }
                        ?: stringResource(Res.string.dinner_empty_meals),
                    style = MaterialTheme.typography.titleLarge,
                )
                tonight?.let { dayDetailText(day = it) }?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        LoomTonalButton(
            modifier = Modifier.fillMaxWidth().testTag("change_tonight"),
            text = stringResource(Res.string.dinner_pick_instead),
            onClick = onChange,
        )
    }
}
