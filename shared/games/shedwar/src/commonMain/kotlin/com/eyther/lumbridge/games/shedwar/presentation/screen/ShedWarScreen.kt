package com.eyther.lumbridge.games.shedwar.presentation.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.shedwar.domain.battle.ShedBattle
import com.eyther.lumbridge.games.shedwar.domain.model.FeudDomain
import com.eyther.lumbridge.games.shedwar.domain.model.ShedRecordDomain
import com.eyther.lumbridge.games.shedwar.domain.model.WarDomain
import com.eyther.lumbridge.games.shedwar.presentation.components.ResultPage
import com.eyther.lumbridge.games.shedwar.presentation.components.WarActions
import com.eyther.lumbridge.games.shedwar.presentation.components.WarPage
import com.eyther.lumbridge.games.shedwar.presentation.viewmodel.contracts.ShedScreenViewModelContract
import com.eyther.lumbridge.games.shedwar.presentation.viewmodel.contracts.WarGlance
import com.eyther.lumbridge.games.shedwar.presentation.viewmodel.contracts.WarResult

/** The war itself, and how it ended. */
@Composable
fun ShedWarScreen(
    viewModel: ShedScreenViewModelContract,
    sprites: SpriteSheet?,
    onLeave: () -> Unit,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    val battle by viewModel.battle.platformCollectAsStateOnStart()
    // A phone that closed the app opens it here again, before anybody chose what to play.
    LaunchedEffect(state.loading) {
        if (!state.loading && battle == null) onLeave()
    }
    ShedWarInnerScreen(
        battle = battle,
        glance = state.glance,
        war = state.war,
        result = state.result,
        record = state.record,
        speed = state.speed,
        sprites = sprites,
        actions = WarActions(
            onPlayed = viewModel::advance,
            onSent = viewModel::onSent,
            onShelfBought = viewModel::onShelfBought,
            onUnleashed = viewModel::onUnleashed,
            onAgedUp = viewModel::onAgedUp,
            onSpeed = viewModel::onSpeed,
            onLeave = onLeave,
        ),
        onFeud = viewModel::onFeudStarted,
        onStreet = viewModel::onStreetStarted,
    )
}

@Composable
private fun ShedWarInnerScreen(
    battle: ShedBattle?,
    glance: WarGlance?,
    war: WarDomain?,
    result: WarResult?,
    record: ShedRecordDomain,
    speed: Int,
    sprites: SpriteSheet?,
    actions: WarActions,
    onFeud: (feud: FeudDomain) -> Unit,
    onStreet: () -> Unit,
) {
    if (battle == null || glance == null || war == null || sprites == null) return
    WarPage(
        battle = battle,
        glance = glance,
        speed = speed,
        running = result == null,
        sprites = sprites,
        actions = actions,
    )
    if (result == null) return
    ResultPage(
        war = war,
        result = result,
        record = record,
        sprites = sprites,
        onAgain = {
            when (war) {
                is WarDomain.NextDoor -> onFeud(war.feud)
                is WarDomain.Street -> onStreet()
            }
        },
        onMenu = actions.onLeave,
    )
}
