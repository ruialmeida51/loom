package com.eyther.lumbridge.features.home.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.LoomToneButton
import com.eyther.lumbridge.core.presentation.components.ToneCard
import com.eyther.lumbridge.core.presentation.components.drawing.Drawing
import com.eyther.lumbridge.core.presentation.components.drawing.LoomDrawing
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.core.presentation.theme.LoomTone
import com.eyther.lumbridge.features.dinner.domain.model.DinnerKindDomain
import com.eyther.lumbridge.features.home.generated.resources.Res
import com.eyther.lumbridge.features.home.generated.resources.house_birthday_in
import com.eyther.lumbridge.features.home.generated.resources.house_birthday_today
import com.eyther.lumbridge.features.home.generated.resources.house_dinner
import com.eyther.lumbridge.features.home.generated.resources.house_dinner_about
import com.eyther.lumbridge.features.home.generated.resources.house_dinner_away
import com.eyther.lumbridge.features.home.generated.resources.house_dinner_empty
import com.eyther.lumbridge.features.home.generated.resources.house_dinner_leftovers
import com.eyther.lumbridge.features.home.generated.resources.house_dinner_tonight
import com.eyther.lumbridge.features.home.generated.resources.house_games
import com.eyther.lumbridge.features.home.generated.resources.house_games_description
import com.eyther.lumbridge.features.home.generated.resources.house_games_play
import com.eyther.lumbridge.features.home.generated.resources.house_notes
import com.eyther.lumbridge.features.home.generated.resources.house_notes_about
import com.eyther.lumbridge.features.home.generated.resources.house_savings
import com.eyther.lumbridge.features.home.generated.resources.house_savings_about
import com.eyther.lumbridge.features.home.generated.resources.house_savings_progress
import com.eyther.lumbridge.features.home.generated.resources.house_wishlists
import com.eyther.lumbridge.features.home.generated.resources.house_wishlists_about
import com.eyther.lumbridge.features.home.presentation.model.HouseBirthdayUi
import com.eyther.lumbridge.features.home.presentation.model.HouseDinnerUi
import com.eyther.lumbridge.features.home.presentation.model.HouseSavingsUi
import com.eyther.lumbridge.features.home.presentation.model.HouseTilesUi
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

private val TileMinHeight = 126.dp
private val TileDrawingSize = 72.dp

/** The things a home keeps together, two by two, and the games under them. */
@Composable
internal fun HouseTiles(
    tiles: HouseTilesUi,
    onDinner: () -> Unit,
    onSavings: () -> Unit,
    onWishlists: () -> Unit,
    onNotes: () -> Unit,
    onGames: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(LoomSpacing.content)) {
        TileRow {
            HouseTile(
                modifier = Modifier.weight(1f).fillMaxHeight().testTag("house_dinner"),
                tone = LoomTone.PEACH,
                drawing = LoomDrawing.POT,
                title = stringResource(Res.string.house_dinner),
                detail = dinnerText(dinner = tiles.dinner),
                onClick = onDinner,
            )
            HouseTile(
                modifier = Modifier.weight(1f).fillMaxHeight().testTag("house_savings"),
                tone = LoomTone.MINT,
                drawing = LoomDrawing.JAR,
                title = stringResource(Res.string.house_savings),
                detail = savingsText(savings = tiles.savings),
                onClick = onSavings,
            )
        }
        TileRow {
            HouseTile(
                modifier = Modifier.weight(1f).fillMaxHeight().testTag("house_wishlists"),
                tone = LoomTone.ROSE,
                drawing = LoomDrawing.GIFT,
                title = stringResource(Res.string.house_wishlists),
                detail = birthdayText(birthday = tiles.birthday),
                onClick = onWishlists,
            )
            HouseTile(
                modifier = Modifier.weight(1f).fillMaxHeight().testTag("house_notes"),
                tone = LoomTone.SKY,
                drawing = LoomDrawing.NOTEPAD,
                title = stringResource(Res.string.house_notes),
                detail = stringResource(Res.string.house_notes_about),
                onClick = onNotes,
            )
        }
        GamesCard(onClick = onGames)
    }
}

@Composable
private fun GamesCard(onClick: () -> Unit) {
    ToneCard(
        modifier = Modifier.testTag("open_games"),
        tone = LoomTone.LILAC,
        onClick = onClick,
        contentPadding = PaddingValues(LoomSpacing.medium),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Drawing(
                modifier = Modifier.size(width = 76.dp, height = 60.dp),
                drawing = LoomDrawing.GUARD,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(Res.string.house_games),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = stringResource(Res.string.house_games_description),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            LoomToneButton(
                modifier = Modifier,
                tone = LoomTone.LILAC,
                text = stringResource(Res.string.house_games_play),
                onClick = onClick,
                compact = true,
            )
        }
    }
}

@Composable
private fun TileRow(content: @Composable RowScope.() -> Unit) {
    Row(
        modifier = Modifier.height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(LoomSpacing.content),
        content = content,
    )
}

@Composable
private fun HouseTile(
    tone: LoomTone,
    drawing: LoomDrawing,
    title: String,
    detail: String,
    onClick: () -> Unit,
    modifier: Modifier,
) {
    ToneCard(
        modifier = modifier.heightIn(min = TileMinHeight),
        tone = tone,
        onClick = onClick,
        contentPadding = PaddingValues(LoomSpacing.medium),
        verticalArrangement = Arrangement.spacedBy(0.dp),
    ) {
        Drawing(
            modifier = Modifier
                .align(Alignment.End)
                .size(width = TileDrawingSize, height = 58.dp),
            drawing = drawing,
        )
        Text(text = title, style = MaterialTheme.typography.titleMedium)
        Text(
            text = detail,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun dinnerText(dinner: HouseDinnerUi?): String =
    if (dinner == null) stringResource(Res.string.house_dinner_about)
    else
        when (dinner.kind) {
            DinnerKindDomain.MEAL ->
                stringResource(Res.string.house_dinner_tonight, dinner.meal)
            DinnerKindDomain.LEFTOVERS -> stringResource(Res.string.house_dinner_leftovers)
            DinnerKindDomain.AWAY -> stringResource(Res.string.house_dinner_away)
            null -> stringResource(Res.string.house_dinner_empty)
        }

@Composable
private fun savingsText(savings: HouseSavingsUi?): String =
    when {
        savings == null -> stringResource(Res.string.house_savings_about)
        savings.percent == null -> savings.name
        else ->
            stringResource(Res.string.house_savings_progress, savings.name, savings.percent)
    }

@Composable
private fun birthdayText(birthday: HouseBirthdayUi?): String =
    when {
        birthday == null -> stringResource(Res.string.house_wishlists_about)
        birthday.daysLeft == 0 ->
            stringResource(Res.string.house_birthday_today, birthday.name)
        else ->
            pluralStringResource(
                Res.plurals.house_birthday_in,
                birthday.daysLeft,
                birthday.daysLeft,
                birthday.name,
            )
    }
