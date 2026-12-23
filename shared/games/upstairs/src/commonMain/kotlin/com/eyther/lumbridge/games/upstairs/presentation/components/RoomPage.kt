package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.runtime.Composable
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsPageDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsRecordDomain
import com.eyther.lumbridge.games.upstairs.domain.model.UnlockDomain

/** The room behind the door that was opened. Fights and the doors themselves have boards. */
@Composable
internal fun RoomPage(
    page: StairsPageDomain,
    climb: ClimbDomain,
    record: StairsRecordDomain,
    unlocked: List<UnlockDomain>,
    sprites: SpriteSheet,
    actions: RoomActions,
) {
    when (page) {
        is StairsPageDomain.Reward -> RewardPage(
            page = page,
            climb = climb,
            sprites = sprites,
            onTaken = actions.onRewardTaken,
        )
        is StairsPageDomain.Find -> FindPage(
            keepsakes = page.keepsakes,
            climb = climb,
            sprites = sprites,
            onFound = actions.onFound,
        )
        is StairsPageDomain.Odd ->
            OddPage(room = page.room, climb = climb, sprites = sprites, onChosen = actions.onChosen)
        is StairsPageDomain.Tea ->
            TeaPage(heals = page.heals, climb = climb, sprites = sprites, actions = actions)
        is StairsPageDomain.Workbench ->
            WorkbenchPage(climb = climb, sprites = sprites, actions = actions)
        is StairsPageDomain.SwapTable ->
            SwapTablePage(items = page.items, climb = climb, sprites = sprites, actions = actions)
        is StairsPageDomain.Sharpen -> SharpenPage(
            climb = climb,
            sprites = sprites,
            onSharpened = actions.onSharpened,
            onNeverMind = actions.onNeverMind,
        )
        is StairsPageDomain.LoseCard -> LoseCardPage(
            climb = climb,
            sprites = sprites,
            onCardLost = actions.onCardLost,
            onNeverMind = actions.onNeverMind,
        )
        is StairsPageDomain.TopOfTheStairs -> TopPage(
            climb = climb,
            record = record,
            unlocked = unlocked,
            sprites = sprites,
            actions = actions,
        )
        is StairsPageDomain.Doors, is StairsPageDomain.Fight, is StairsPageDomain.Over -> Unit
    }
}
