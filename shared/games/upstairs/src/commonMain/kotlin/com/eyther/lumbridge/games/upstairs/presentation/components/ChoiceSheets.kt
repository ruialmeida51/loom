package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import com.eyther.lumbridge.games.common.presentation.sprites.PixelPicture
import com.eyther.lumbridge.games.common.presentation.components.GameRow
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.upstairs.domain.model.HeroDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsRecordDomain
import com.eyther.lumbridge.games.upstairs.domain.model.TroubleDomain
import com.eyther.lumbridge.games.upstairs.domain.model.UnlockDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.climber
import com.eyther.lumbridge.games.upstairs.generated.resources.to_find_them
import com.eyther.lumbridge.games.upstairs.generated.resources.trouble_all
import com.eyther.lumbridge.games.upstairs.generated.resources.trouble_beaten
import com.eyther.lumbridge.games.upstairs.generated.resources.trouble_locked
import com.eyther.lumbridge.games.upstairs.generated.resources.trouble_title
import com.eyther.lumbridge.games.upstairs.presentation.board.picture
import com.eyther.lumbridge.games.upstairs.presentation.text.goalText
import com.eyther.lumbridge.games.upstairs.presentation.text.words
import org.jetbrains.compose.resources.stringResource

/** Everybody who can climb, and what it takes to find the others. */
@Composable
internal fun HeroSheet(
    record: StairsRecordDomain,
    sprites: PixelSheet,
    onHero: (hero: HeroDomain) -> Unit,
    onClose: () -> Unit,
) = HouseSheet(title = stringResource(Res.string.climber), onClose = onClose) {
    for (hero in HeroDomain.entries) {
        val here = record.has(hero)
        val unlock = UnlockDomain.entries.firstOrNull { it.hero == hero }
        val chosen = record.hero == hero
        GameRow(
            modifier = Modifier
                .testTag("stairs_hero_${hero.name.lowercase()}")
                .semantics { selected = chosen },
            title = stringResource(hero.words.name),
            text = if (here || unlock == null) {
                stringResource(hero.words.does)
            } else {
                stringResource(Res.string.to_find_them, goalText(unlock))
            },
            picture = { modifier ->
                PixelPicture(modifier = modifier, name = hero.picture, sprites = sprites)
            },
            marked = chosen,
            enabled = here,
            onClick = {
                onHero(hero)
                onClose()
            },
        )
    }
}

/** How much trouble the house may make. Each step opens once the one before is beaten. */
@Composable
internal fun TroubleSheet(
    record: StairsRecordDomain,
    onTrouble: (trouble: TroubleDomain) -> Unit,
    onClose: () -> Unit,
) = HouseSheet(title = stringResource(Res.string.trouble_title), onClose = onClose) {
    val hero = stringResource(record.hero.words.name)
    val most = record.mostTrouble(record.hero)
    val beaten = record.tops[record.hero]
    SheetText(stringResource(Res.string.trouble_all))
    for (trouble in TroubleDomain.entries) {
        val open = trouble <= most
        val chosen = trouble == minOf(record.trouble, most)
        GameRow(
            modifier = Modifier
                .testTag("stairs_trouble_${trouble.name.lowercase()}")
                .semantics { selected = chosen },
            title = stringResource(trouble.words.name),
            text = if (open) {
                stringResource(trouble.words.does)
            } else {
                stringResource(Res.string.trouble_locked, hero)
            },
            end = if (beaten != null && trouble <= beaten) {
                stringResource(Res.string.trouble_beaten)
            } else {
                null
            },
            marked = chosen,
            enabled = open,
            onClick = {
                onTrouble(trouble)
                onClose()
            },
        )
    }
}
