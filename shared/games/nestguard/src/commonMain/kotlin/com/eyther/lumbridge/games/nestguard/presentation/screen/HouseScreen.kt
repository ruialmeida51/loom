package com.eyther.lumbridge.games.nestguard.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.ToneNavigationCard
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.core.presentation.theme.LoomTone
import com.eyther.lumbridge.games.common.presentation.components.GameScaffold
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.text.gameNumber
import com.eyther.lumbridge.games.nestguard.domain.model.GoalDomain
import com.eyther.lumbridge.games.nestguard.generated.resources.Res
import com.eyther.lumbridge.games.nestguard.generated.resources.finds_of
import com.eyther.lumbridge.games.nestguard.generated.resources.heroes
import com.eyther.lumbridge.games.nestguard.generated.resources.per_hour
import com.eyther.lumbridge.games.nestguard.generated.resources.per_hour_text
import com.eyther.lumbridge.games.nestguard.generated.resources.spring_clean
import com.eyther.lumbridge.games.nestguard.generated.resources.spring_clean_closed
import com.eyther.lumbridge.games.nestguard.generated.resources.title
import com.eyther.lumbridge.games.nestguard.presentation.components.ButtonCount
import com.eyther.lumbridge.games.nestguard.presentation.components.HouseNote
import com.eyther.lumbridge.games.nestguard.presentation.components.HousePicture
import com.eyther.lumbridge.games.nestguard.presentation.components.PlaceCard
import com.eyther.lumbridge.games.nestguard.presentation.components.StairsCard
import com.eyther.lumbridge.games.nestguard.presentation.viewmodel.contracts.NestGuardScreenViewModelContract
import com.eyther.lumbridge.games.nestguard.presentation.viewmodel.contracts.NestGuardState
import org.jetbrains.compose.resources.stringResource

@Composable
fun HouseScreen(
    viewModel: NestGuardScreenViewModelContract,
    sprites: SpriteSheet?,
    onBack: () -> Unit,
    onPlay: () -> Unit,
    onHeroes: (goal: GoalDomain?) -> Unit,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    HouseInnerScreen(
        state = state,
        sprites = sprites,
        onBack = onBack,
        onPlay = onPlay,
        onHeroes = onHeroes,
        onStairs = {
            viewModel.onClimb(!state.progress.climbing)
            if (!state.progress.climbing) onPlay()
        },
    )
}

@Composable
private fun HouseInnerScreen(
    state: NestGuardState,
    sprites: SpriteSheet?,
    onBack: () -> Unit,
    onPlay: () -> Unit,
    onHeroes: (goal: GoalDomain?) -> Unit,
    onStairs: () -> Unit,
) {
    val rules = state.rules
    GameScaffold(
        title = stringResource(Res.string.title),
        onBack = onBack,
        actions = {
            if (sprites != null) {
                ButtonCount(
                    modifier = Modifier.padding(end = LoomSpacing.content),
                    sprites = sprites,
                    buttons = state.progress.buttons,
                )
            }
        },
    ) { padding ->
        if (rules == null || sprites == null) return@GameScaffold
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .testTag("nest_house")
                .padding(LoomSpacing.content),
            verticalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
        ) {
            HousePicture(progress = state.progress, sprites = sprites)
            PlaceCard(state = state, rules = rules, onGoal = onHeroes, onCarryOn = onPlay)
            ToneNavigationCard(
                modifier = Modifier.testTag("nest_heroes"),
                tone = LoomTone.MINT,
                glyph = Glyph.HOUSEHOLD,
                title = stringResource(Res.string.heroes),
                description = stringResource(Res.string.finds_of, state.progress.found.size),
                onClick = { onHeroes(null) },
            )
            if (state.progress.stairsOpen) {
                StairsCard(
                    best = state.progress.climb?.best,
                    climbing = state.progress.climbing,
                    onStairs = onStairs,
                )
            }
            HouseNote(
                glyph = Glyph.CLOCK,
                tone = LoomTone.PEACH,
                title = stringResource(Res.string.per_hour, gameNumber(rules.idlePerHour)),
                text = stringResource(Res.string.per_hour_text, rules.jarHours),
            )
            if (!state.progress.finished) {
                HouseNote(
                    glyph = Glyph.BULB,
                    tone = LoomTone.LILAC,
                    title = stringResource(Res.string.spring_clean),
                    text = stringResource(Res.string.spring_clean_closed),
                )
            }
        }
    }
}
