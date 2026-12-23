package com.eyther.lumbridge.games.upstairs.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.common.presentation.components.GameScaffold
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.upstairs.domain.climb.Unlocks
import com.eyther.lumbridge.games.upstairs.domain.model.StairsRecordDomain
import com.eyther.lumbridge.games.upstairs.domain.model.UnlockDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.gave_up
import com.eyther.lumbridge.games.upstairs.generated.resources.part_done
import com.eyther.lumbridge.games.upstairs.generated.resources.yours
import com.eyther.lumbridge.games.upstairs.presentation.board.picture
import com.eyther.lumbridge.games.upstairs.presentation.components.DrawnPicture
import com.eyther.lumbridge.games.upstairs.presentation.components.HouseRow
import com.eyther.lumbridge.games.upstairs.presentation.text.doesText
import com.eyther.lumbridge.games.upstairs.presentation.text.goalText
import com.eyther.lumbridge.games.upstairs.presentation.text.nameText
import com.eyther.lumbridge.games.upstairs.presentation.viewmodel.contracts.StairsScreenViewModelContract
import org.jetbrains.compose.resources.stringResource

private const val WHOLE = 100

/** Everything the house can give up, and how close each of them is. */
@Composable
fun StairsUnlocksScreen(
    viewModel: StairsScreenViewModelContract,
    sprites: SpriteSheet?,
    onBack: () -> Unit,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    StairsUnlocksInnerScreen(record = state.record, sprites = sprites, onBack = onBack)
}

@Composable
private fun StairsUnlocksInnerScreen(
    record: StairsRecordDomain,
    sprites: SpriteSheet?,
    onBack: () -> Unit,
) {
    GameScaffold(title = stringResource(Res.string.gave_up), onBack = onBack) { padding ->
        if (sprites == null) return@GameScaffold
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .testTag("stairs_unlocks_content")
                .padding(LoomSpacing.content),
            verticalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
        ) {
            for (unlock in UnlockDomain.entries) {
                val yours = unlock in record.unlocked
                val part = (Unlocks.progress(unlock = unlock, record = record) * WHOLE).toInt()
                val gift = unlock.keepsake
                HouseRow(
                    name = stringResource(unlock.nameText),
                    text = if (yours && gift != null) {
                        stringResource(gift.doesText)
                    } else {
                        stringResource(unlock.goalText)
                    },
                    picture = {
                        DrawnPicture(
                            sprites = sprites,
                            picture = unlock.picture,
                            hidden = !yours,
                        )
                    },
                    end = if (yours) {
                        stringResource(Res.string.yours)
                    } else {
                        stringResource(Res.string.part_done, part)
                    },
                )
            }
        }
    }
}
