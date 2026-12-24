package com.eyther.lumbridge.games.nestguard.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.common.presentation.components.GameRow
import com.eyther.lumbridge.games.common.presentation.components.GameScaffold
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteImage
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite
import com.eyther.lumbridge.games.nestguard.domain.model.DustDomain
import com.eyther.lumbridge.games.nestguard.domain.model.NestProgressDomain
import com.eyther.lumbridge.games.nestguard.domain.model.PlaceDomain
import com.eyther.lumbridge.games.nestguard.domain.model.RoomDomain
import com.eyther.lumbridge.games.nestguard.generated.resources.Res
import com.eyther.lumbridge.games.nestguard.generated.resources.carry_on
import com.eyther.lumbridge.games.nestguard.generated.resources.fixes
import com.eyther.lumbridge.games.nestguard.generated.resources.fixes_text
import com.eyther.lumbridge.games.nestguard.generated.resources.play_level
import com.eyther.lumbridge.games.nestguard.generated.resources.stairs
import com.eyther.lumbridge.games.nestguard.generated.resources.stairs_best
import com.eyther.lumbridge.games.nestguard.generated.resources.stairs_closed
import com.eyther.lumbridge.games.nestguard.generated.resources.stairs_new
import com.eyther.lumbridge.games.nestguard.generated.resources.title
import com.eyther.lumbridge.games.nestguard.presentation.board.sprite
import com.eyther.lumbridge.games.nestguard.presentation.components.NewRoundDialog
import com.eyther.lumbridge.games.nestguard.presentation.components.RoomSection
import com.eyther.lumbridge.games.nestguard.presentation.components.StarCount
import com.eyther.lumbridge.games.nestguard.presentation.viewmodel.contracts.NestGuardScreenViewModelContract
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun RoomsScreen(
    viewModel: NestGuardScreenViewModelContract,
    sprites: SpriteSheet?,
    onBack: () -> Unit,
    onBattle: () -> Unit,
    onUpgrades: () -> Unit,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    val progress = state.progress
    GameScaffold(
        title = stringResource(Res.string.title),
        onBack = onBack,
        actions = {
            if (progress != null && sprites != null) {
                StarCount(
                    modifier = Modifier.padding(end = LoomSpacing.medium),
                    stars = progress.starsWon,
                    sprites = sprites,
                )
            }
        },
    ) { padding ->
        if (progress != null && sprites != null) {
            InnerRoomsScreen(
                modifier = Modifier.padding(padding),
                progress = progress,
                sprites = sprites,
                onPlay = { place ->
                    viewModel.onPlay(place)
                    onBattle()
                },
                onCarryOn = {
                    viewModel.onCarryOn()
                    onBattle()
                },
                onUpgrades = onUpgrades,
            )
        }
    }
}

@Composable
private fun InnerRoomsScreen(
    progress: NestProgressDomain,
    sprites: SpriteSheet,
    onPlay: (place: PlaceDomain) -> Unit,
    onCarryOn: () -> Unit,
    onUpgrades: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val run = progress.run
    var asked by remember { mutableStateOf<PlaceDomain?>(null) }
    val play = { place: PlaceDomain ->
        when {
            run == null -> onPlay(place)
            run.place == place -> onCarryOn()
            else -> asked = place
        }
    }
    Column(modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        Column(
            modifier = Modifier
                .testTag("nest_rooms")
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .widthIn(max = WidestPage)
                .padding(LoomSpacing.content),
            verticalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
        ) {
            for ((room, boss) in Bosses) {
                RoomSection(
                    room = room,
                    boss = boss,
                    progress = progress,
                    sprites = sprites,
                    onLevel = { level -> play(PlaceDomain.Level(level)) },
                )
            }
            StairsRow(
                progress = progress,
                sprites = sprites,
                onClick = { play(PlaceDomain.Stairs) },
            )
            GameRow(
                modifier = Modifier.testTag("nest_upgrades"),
                title = stringResource(Res.string.fixes),
                text = stringResource(Res.string.fixes_text, progress.starsLeft),
                onClick = onUpgrades,
            ) { picture ->
                SpriteImage(modifier = picture, span = 50f) { middle ->
                    drawSprite(sprite = sprites["fix_jar"], at = middle)
                }
            }
        }
        val next = progress.furthest
        LoomButton(
            modifier = Modifier
                .widthIn(max = WidestPage)
                .fillMaxWidth()
                .padding(LoomSpacing.content)
                .testTag("nest_play"),
            text = if (run == null) {
                stringResource(Res.string.play_level, next.ordinal + 1)
            } else {
                stringResource(Res.string.carry_on, run.wavesCome + 1)
            },
            onClick = { if (run == null) onPlay(PlaceDomain.Level(next)) else onCarryOn() },
        )
    }
    val other = asked
    if (other != null && run != null) {
        NewRoundDialog(
            run = run,
            onStart = {
                asked = null
                onPlay(other)
            },
            onKeep = { asked = null },
        )
    }
}

@Composable
private fun StairsRow(
    progress: NestProgressDomain,
    sprites: SpriteSheet,
    onClick: () -> Unit,
) = GameRow(
    modifier = Modifier.testTag("nest_stairs"),
    title = stringResource(Res.string.stairs),
    text = when {
        !progress.stairsOpen -> stringResource(Res.string.stairs_closed)
        progress.bestWaves == 0 -> stringResource(Res.string.stairs_new)
        else -> pluralStringResource(
            Res.plurals.stairs_best,
            progress.bestWaves,
            progress.bestWaves,
        )
    },
    onClick = onClick,
    enabled = progress.stairsOpen,
) { picture ->
    SpriteImage(modifier = picture, span = 50f) { middle ->
        drawSprite(sprite = sprites[DustDomain.SNEAK.sprite], at = middle, scale = 1.5f)
    }
}

private val WidestPage = 560.dp
private val Bosses = listOf(
    RoomDomain.KITCHEN to DustDomain.BIG_BUN,
    RoomDomain.LIVING_ROOM to DustDomain.LEFT_SOCK,
    RoomDomain.ATTIC to DustDomain.DUKE,
)
