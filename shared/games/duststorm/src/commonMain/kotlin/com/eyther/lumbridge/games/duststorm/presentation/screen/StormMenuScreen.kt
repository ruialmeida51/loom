package com.eyther.lumbridge.games.duststorm.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.components.LoomCard
import com.eyther.lumbridge.core.presentation.components.LoomSecondaryButton
import com.eyther.lumbridge.core.presentation.components.NavigationRow
import com.eyther.lumbridge.core.presentation.components.SwitchRow
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.common.presentation.board.BoardPicture
import com.eyther.lumbridge.games.common.presentation.board.PlayArea
import com.eyther.lumbridge.games.common.presentation.components.GameScaffold
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.duststorm.domain.model.StormFindDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormNightDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormSaveDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormWeaponDomain
import com.eyther.lumbridge.games.duststorm.generated.resources.Res
import com.eyther.lumbridge.games.duststorm.generated.resources.bright
import com.eyther.lumbridge.games.duststorm.generated.resources.bright_text
import com.eyther.lumbridge.games.duststorm.generated.resources.carry_on
import com.eyther.lumbridge.games.duststorm.generated.resources.finds
import com.eyther.lumbridge.games.duststorm.generated.resources.finds_count
import com.eyther.lumbridge.games.duststorm.generated.resources.longest
import com.eyther.lumbridge.games.duststorm.generated.resources.menu_text
import com.eyther.lumbridge.games.duststorm.generated.resources.new_night
import com.eyther.lumbridge.games.duststorm.generated.resources.shop
import com.eyther.lumbridge.games.duststorm.generated.resources.shop_description
import com.eyther.lumbridge.games.duststorm.generated.resources.start
import com.eyther.lumbridge.games.duststorm.generated.resources.title
import com.eyther.lumbridge.games.duststorm.generated.resources.where
import com.eyther.lumbridge.games.duststorm.generated.resources.who_goes
import com.eyther.lumbridge.games.duststorm.generated.resources.wild
import com.eyther.lumbridge.games.duststorm.generated.resources.wild_text
import com.eyther.lumbridge.games.duststorm.presentation.board.drawCover
import com.eyther.lumbridge.games.duststorm.presentation.board.sprite
import com.eyther.lumbridge.games.duststorm.presentation.components.ButtonCount
import com.eyther.lumbridge.games.duststorm.presentation.components.StormPicture
import com.eyther.lumbridge.games.duststorm.presentation.components.StormRow
import com.eyther.lumbridge.games.duststorm.presentation.components.rememberStormSprites
import com.eyther.lumbridge.games.duststorm.presentation.text.aboutText
import com.eyther.lumbridge.games.duststorm.presentation.text.doesText
import com.eyther.lumbridge.games.duststorm.presentation.text.duration
import com.eyther.lumbridge.games.duststorm.presentation.text.nameText
import com.eyther.lumbridge.games.duststorm.presentation.text.nightTime
import com.eyther.lumbridge.games.duststorm.presentation.viewmodel.contracts.StormHostViewModelContract
import org.jetbrains.compose.resources.stringResource

@Composable
fun StormMenuScreen(
    viewModel: StormHostViewModelContract,
    onBack: () -> Unit,
    onNight: () -> Unit,
    onHeroes: () -> Unit,
    onRooms: () -> Unit,
    onShop: () -> Unit,
    onFinds: () -> Unit,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    StormMenuInnerScreen(
        save = state.save,
        sprites = rememberStormSprites(),
        onBack = onBack,
        onNight = onNight,
        onNewNight = {
            viewModel.onNewNight()
            onNight()
        },
        onShop = onShop,
        onFinds = onFinds,
        onHeroes = onHeroes,
        onRooms = onRooms,
        onWild = viewModel::onWild,
        onBright = viewModel::onBright,
    )
}

private val CoverHeight = 180.dp
private val CoverArea = PlayArea(top = 6f, bottom = 194f)

@Composable
private fun StormMenuInnerScreen(
    save: StormSaveDomain?,
    sprites: PixelSheet?,
    onBack: () -> Unit,
    onNight: () -> Unit,
    onNewNight: () -> Unit,
    onShop: () -> Unit,
    onFinds: () -> Unit,
    onHeroes: () -> Unit,
    onRooms: () -> Unit,
    onWild: (wild: Boolean) -> Unit,
    onBright: (bright: Boolean) -> Unit,
) {
    if (save == null || sprites == null) return
    GameScaffold(
        title = stringResource(Res.string.title),
        onBack = onBack,
        actions = {
            ButtonCount(
                modifier = Modifier.padding(end = LoomSpacing.content),
                sprites = sprites,
                buttons = save.buttons,
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .testTag("dust_storm")
                .padding(LoomSpacing.content),
            verticalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
        ) {
            BoardPicture(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(CoverHeight)
                    .clip(MaterialTheme.shapes.extraLarge),
                playArea = CoverArea,
            ) { area -> drawCover(area = area, hero = save.hero, sprites = sprites) }
            Text(
                modifier = Modifier.fillMaxWidth(),
                text = stringResource(Res.string.menu_text),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            NightButtons(night = save.night, onNight = onNight, onNewNight = onNewNight)
            ChoiceRows(
                save = save,
                sprites = sprites,
                onHeroes = onHeroes,
                onRooms = onRooms,
                onWild = onWild,
            )
            LoomCard(contentPadding = PaddingValues(), verticalArrangement = Arrangement.Top) {
                NavigationRow(
                    modifier = Modifier.testTag("storm_open_shop"),
                    title = stringResource(Res.string.shop),
                    description = stringResource(Res.string.shop_description),
                    onClick = onShop,
                )
                NavigationRow(
                    modifier = Modifier.testTag("storm_open_finds"),
                    title = stringResource(Res.string.finds),
                    description = stringResource(
                        Res.string.finds_count,
                        save.found,
                        StormFindDomain.entries.size + StormWeaponDomain.entries.size,
                    ),
                    onClick = onFinds,
                )
                SwitchRow(
                    title = stringResource(Res.string.bright),
                    description = stringResource(Res.string.bright_text),
                    checked = save.bright,
                    onCheckedChange = onBright,
                )
            }
            if (save.longest > 0) {
                Text(
                    modifier = Modifier.fillMaxWidth(),
                    text = stringResource(Res.string.longest, duration(save.longest)),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun NightButtons(
    night: StormNightDomain?,
    onNight: () -> Unit,
    onNewNight: () -> Unit,
) {
    LoomButton(
        modifier = Modifier.fillMaxWidth().testTag("storm_start"),
        text = if (night == null) {
            stringResource(Res.string.start)
        } else {
            stringResource(Res.string.carry_on, nightTime(night.seconds))
        },
        onClick = onNight,
    )
    if (night != null) {
        LoomSecondaryButton(
            modifier = Modifier.fillMaxWidth(),
            text = stringResource(Res.string.new_night),
            onClick = onNewNight,
        )
    }
}

// Who goes and where, each with everything there is to know about it a tap away.
@Composable
private fun ChoiceRows(
    save: StormSaveDomain,
    sprites: PixelSheet,
    onHeroes: () -> Unit,
    onRooms: () -> Unit,
    onWild: (wild: Boolean) -> Unit,
) {
    StormRow(
        modifier = Modifier.testTag("storm_open_heroes"),
        title = stringResource(save.hero.nameText),
        text = stringResource(save.hero.doesText),
        over = stringResource(Res.string.who_goes),
        onClick = onHeroes,
        picture = { StormPicture(sprites = sprites, name = save.hero.sprite) },
        trailing = { Onwards() },
    )
    StormRow(
        modifier = Modifier.testTag("storm_open_rooms"),
        title = stringResource(save.room.nameText),
        text = stringResource(save.room.aboutText),
        over = stringResource(Res.string.where),
        onClick = onRooms,
        picture = { StormPicture(sprites = sprites, name = save.room.sprite) },
        trailing = { Onwards() },
    )
    if (save.hasDawned(save.room)) {
        LoomCard(contentPadding = PaddingValues()) {
            SwitchRow(
                title = stringResource(Res.string.wild),
                description = stringResource(Res.string.wild_text),
                checked = save.wild,
                onCheckedChange = onWild,
            )
        }
    }
}

@Composable
private fun Onwards() = LoomIcon(
    modifier = Modifier.size(20.dp),
    glyph = Glyph.CHEVRON_RIGHT,
    decorative = true,
)
