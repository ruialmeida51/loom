package com.eyther.lumbridge.features.dinner.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.ActionProgress
import com.eyther.lumbridge.core.presentation.components.HeaderLink
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.components.LoomCard
import com.eyther.lumbridge.core.presentation.components.LoomTonalButton
import com.eyther.lumbridge.core.presentation.components.MemberAvatar
import com.eyther.lumbridge.core.presentation.components.QuietNote
import com.eyther.lumbridge.core.presentation.components.SectionTitle
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.resources.joinedText
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.dinner.domain.model.DinnerBookDomain
import com.eyther.lumbridge.features.dinner.domain.model.DinnerDayDomain
import com.eyther.lumbridge.features.dinner.domain.model.IngredientDomain
import com.eyther.lumbridge.features.dinner.domain.model.MealDomain
import com.eyther.lumbridge.features.dinner.generated.resources.Res
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_add_count
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_already_on_list
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_change
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_cook_this
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_empty_meals
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_open_recipe
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_pick_instead
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_shuffle
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_you_may_need
import com.eyther.lumbridge.features.dinner.presentation.mapper.cookText
import com.eyther.lumbridge.features.dinner.presentation.mapper.dayDetailText
import com.eyther.lumbridge.features.dinner.presentation.mapper.dayTitleText
import com.eyther.lumbridge.features.dinner.presentation.mapper.favouriteText
import com.eyther.lumbridge.features.dinner.presentation.mapper.mealSummaryText
import com.eyther.lumbridge.features.dinner.presentation.model.DinnerActionUi
import com.eyther.lumbridge.features.dinner.presentation.model.MealNeedsUi
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import kotlinx.collections.immutable.ImmutableList
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

private val TonightPictureHeight = 156.dp
private val FanAvatarSize = 24.dp

/** Tonight's card, and what its meal still needs. */
internal fun LazyListScope.tonightItems(
    tonight: DinnerDayDomain?,
    meal: MealDomain?,
    needs: MealNeedsUi,
    book: DinnerBookDomain,
    people: ImmutableList<MemberDomain>,
    userId: String,
    today: LocalDate,
    listName: String?,
    acting: DinnerActionUi?,
    onCook: () -> Unit,
    onShuffle: () -> Unit,
    onChange: () -> Unit,
    onMeal: (mealKey: String) -> Unit,
    onToggle: (ingredient: IngredientDomain, atHome: Boolean) -> Unit,
    onAddToList: (ingredients: List<IngredientDomain>) -> Unit,
) {
    item(key = "tonight") {
        if (meal == null)
            NoMealTonight(tonight = tonight, onChange = onChange)
        else
            TonightCard(
                meal = meal,
                tonight = tonight,
                book = book,
                people = people,
                userId = userId,
                today = today,
                acting = acting,
                onCook = onCook,
                onShuffle = onShuffle,
                onChange = onChange,
                onMeal = { onMeal(meal.key) },
            )
    }
    if (needs.notOnList.isNotEmpty()) {
        item(key = "needs_title") {
            NeedsTitle(
                needed = needs.needed,
                hasList = listName != null,
                acting = acting,
                onAddToList = onAddToList,
            )
        }
        item(key = "needs") { IngredientRows(ingredients = needs.notOnList, onToggle = onToggle) }
    }
    if (needs.onList.isNotEmpty() && listName != null)
        item(key = "on_list") {
            QuietNote(
                glyph = Glyph.CHECK,
                text = stringResource(
                    Res.string.dinner_already_on_list,
                    listName,
                    joinedText(needs.onList),
                ),
            )
        }
}

@Composable
private fun NeedsTitle(
    needed: ImmutableList<IngredientDomain>,
    hasList: Boolean,
    acting: DinnerActionUi?,
    onAddToList: (ingredients: List<IngredientDomain>) -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        SectionTitle(
            modifier = Modifier.weight(1f),
            title = stringResource(Res.string.dinner_you_may_need),
        )
        when {
            acting == DinnerActionUi.ADD_TO_LIST -> ActionProgress()
            needed.isNotEmpty() && hasList ->
                HeaderLink(
                    modifier = Modifier.testTag("add_tonight_needs"),
                    text = pluralStringResource(
                        Res.plurals.dinner_add_count,
                        needed.size,
                        needed.size,
                    ),
                    enabled = acting == null,
                    onClick = { onAddToList(needed) },
                )
        }
    }
}

@Composable
private fun TonightCard(
    meal: MealDomain,
    tonight: DinnerDayDomain?,
    book: DinnerBookDomain,
    people: ImmutableList<MemberDomain>,
    userId: String,
    today: LocalDate,
    acting: DinnerActionUi?,
    onCook: () -> Unit,
    onShuffle: () -> Unit,
    onChange: () -> Unit,
    onMeal: () -> Unit,
) {
    LoomCard(
        modifier = Modifier.testTag("tonight_card"),
        onClick = onMeal,
        contentPadding = PaddingValues(),
    ) {
        MealPicture(
            modifier = Modifier.fillMaxWidth().height(TonightPictureHeight),
            mealKey = meal.key,
        )
        Column(
            modifier = Modifier.padding(
                start = LoomSpacing.content,
                end = LoomSpacing.content,
                bottom = LoomSpacing.content,
            ),
            verticalArrangement = Arrangement.spacedBy(LoomSpacing.small),
        ) {
            Text(
                modifier = Modifier.testTag("tonight_meal"),
                text = meal.name,
                style = MaterialTheme.typography.headlineSmall,
            )
            Text(
                text = listOfNotNull(
                    cookText(cookId = tonight?.cookId, members = people, userId = userId),
                    mealSummaryText(meal = meal, book = book, today = today),
                )
                    .joinToString(),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FavouriteLine(meal = meal, people = people, userId = userId)
            Row(horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium)) {
                if (tonight == null) {
                    LoomButton(
                        modifier = Modifier.weight(1f).testTag("cook_this"),
                        text = stringResource(Res.string.dinner_cook_this),
                        loading = acting == DinnerActionUi.COOK,
                        enabled = acting == null,
                        onClick = onCook,
                    )
                    LoomTonalButton(
                        modifier = Modifier.testTag("shuffle_meal"),
                        text = stringResource(Res.string.dinner_shuffle),
                        glyph = Glyph.SHUFFLE,
                        enabled = acting == null,
                        onClick = onShuffle,
                    )
                } else {
                    LoomButton(
                        modifier = Modifier.weight(1f),
                        text = stringResource(Res.string.dinner_open_recipe),
                        onClick = onMeal,
                    )
                    LoomTonalButton(
                        modifier = Modifier.testTag("change_tonight"),
                        text = stringResource(Res.string.dinner_change),
                        enabled = acting == null,
                        onClick = onChange,
                    )
                }
            }
        }
    }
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
        Text(
            text = tonight?.let { dayTitleText(day = it) }
                ?: stringResource(Res.string.dinner_empty_meals),
            style = MaterialTheme.typography.headlineSmall,
        )
        tonight?.let { dayDetailText(day = it) }?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        LoomTonalButton(
            modifier = Modifier.fillMaxWidth().testTag("change_tonight"),
            text = stringResource(Res.string.dinner_pick_instead),
            onClick = onChange,
        )
    }
}
