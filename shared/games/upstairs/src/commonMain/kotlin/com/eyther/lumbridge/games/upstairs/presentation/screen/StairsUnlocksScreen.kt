package com.eyther.lumbridge.games.upstairs.presentation.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.games.common.presentation.components.GamePage
import com.eyther.lumbridge.games.common.presentation.components.GameRow
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.upstairs.domain.climb.progress
import com.eyther.lumbridge.games.upstairs.domain.model.StairsRecordDomain
import com.eyther.lumbridge.games.upstairs.domain.model.UnlockDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.gave_up
import com.eyther.lumbridge.games.upstairs.generated.resources.gave_up_text
import com.eyther.lumbridge.games.upstairs.generated.resources.part_done
import com.eyther.lumbridge.games.upstairs.generated.resources.yours
import com.eyther.lumbridge.games.upstairs.presentation.board.picture
import com.eyther.lumbridge.games.upstairs.presentation.components.PixelPicture
import com.eyther.lumbridge.games.upstairs.presentation.text.charmDoes
import com.eyther.lumbridge.games.upstairs.presentation.text.goalText
import com.eyther.lumbridge.games.upstairs.presentation.text.unlockName
import com.eyther.lumbridge.games.upstairs.presentation.viewmodel.contracts.StairsHostViewModelContract
import org.jetbrains.compose.resources.stringResource

private const val PERCENT = 100

/** Everything the house can give up, and how close each of them is. */
@Composable
fun StairsUnlocksScreen(
    viewModel: StairsHostViewModelContract,
    sprites: PixelSheet?,
    onBack: () -> Unit,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    StairsUnlocksInnerScreen(record = state.record, sprites = sprites, onBack = onBack)
}

@Composable
private fun StairsUnlocksInnerScreen(
    record: StairsRecordDomain,
    sprites: PixelSheet?,
    onBack: () -> Unit,
) {
    if (sprites == null) return
    GamePage(
        modifier = Modifier.testTag("stairs_unlocks_content"),
        title = stringResource(Res.string.gave_up),
        text = stringResource(
            Res.string.gave_up_text,
            record.unlocked.size,
            UnlockDomain.entries.size,
        ),
        onBack = onBack,
    ) {
        for (unlock in UnlockDomain.entries) {
            UnlockRow(unlock = unlock, record = record, sprites = sprites)
        }
    }
}

@Composable
private fun UnlockRow(unlock: UnlockDomain, record: StairsRecordDomain, sprites: PixelSheet) {
    val yours = unlock in record.unlocked
    val charm = unlock.charm
    GameRow(
        title = unlockName(unlock),
        text = if (yours && charm != null) charmDoes(charm) else goalText(unlock),
        picture = { modifier ->
            PixelPicture(
                modifier = modifier,
                name = if (yours || unlock.hero != null) unlock.picture else "locked",
                sprites = sprites,
                hidden = !yours,
            )
        },
        end = if (yours) {
            stringResource(Res.string.yours)
        } else {
            stringResource(Res.string.part_done, (record.progress(unlock) * PERCENT).toInt())
        },
    )
}
