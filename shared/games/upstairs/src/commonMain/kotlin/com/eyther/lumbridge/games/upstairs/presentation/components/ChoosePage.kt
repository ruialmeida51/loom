package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.components.LoomSecondaryButton
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.upstairs.domain.StairsTuning
import com.eyther.lumbridge.games.upstairs.domain.climb.floor
import com.eyther.lumbridge.games.upstairs.domain.climb.floorOf
import com.eyther.lumbridge.games.upstairs.domain.climb.hasRoom
import com.eyther.lumbridge.games.upstairs.domain.climb.here
import com.eyther.lumbridge.games.upstairs.domain.climb.places
import com.eyther.lumbridge.games.upstairs.domain.climb.shortcut
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.attic_title
import com.eyther.lumbridge.games.upstairs.generated.resources.choose_play
import com.eyther.lumbridge.games.upstairs.generated.resources.choose_text
import com.eyther.lumbridge.games.upstairs.generated.resources.floor_title
import com.eyther.lumbridge.games.upstairs.generated.resources.pockets
import com.eyther.lumbridge.games.upstairs.generated.resources.sneak_past
import com.eyther.lumbridge.games.upstairs.generated.resources.waiting_title
import com.eyther.lumbridge.games.upstairs.generated.resources.your_charms
import com.eyther.lumbridge.games.upstairs.presentation.text.nameText
import org.jetbrains.compose.resources.stringResource

/** The three stairs of a floor. The one ahead can be climbed, and mostly sneaked past. */
@Composable
internal fun ChoosePage(
    climb: ClimbDomain,
    sprites: PixelSheet,
    actions: ClimbActions,
    onOpened: (opened: Opened) -> Unit,
) {
    val floor = floorOf(climb.stair) + 1
    val attic = floor - StairsTuning.FLOORS
    val shortcut = climb.shortcut(climb.here)
    HousePage(
        modifier = Modifier.testTag("stairs_choosing"),
        sprites = sprites,
        centred = false,
        actions = {
            if (shortcut != null) {
                LoomSecondaryButton(
                    modifier = Modifier.fillMaxWidth().testTag("stairs_sneak"),
                    text = stringResource(
                        Res.string.sneak_past,
                        stringResource(shortcut.nameText),
                    ),
                    enabled = climb.hasRoom(shortcut),
                    onClick = actions.onSneak,
                )
            }
            LoomButton(
                modifier = Modifier.fillMaxWidth().testTag("stairs_start"),
                text = stringResource(Res.string.choose_play),
                onClick = actions.onStart,
            )
        },
    ) {
        ClimbHeader(
            title = if (attic > 0) {
                stringResource(Res.string.attic_title, attic)
            } else {
                stringResource(Res.string.floor_title, floor)
            },
            text = stringResource(Res.string.choose_text),
            buttons = climb.buttons,
            sprites = sprites,
            onLeave = actions.onLeave,
        )
        for (stair in climb.floor()) {
            StairCard(
                climb = climb,
                stair = stair,
                sprites = sprites,
                onComplain = actions.onComplain,
            )
        }
        if (climb.waiting.isNotEmpty()) {
            val names = climb.waiting.map { stringResource(it.nameText) }.joinToString()
            HouseNote(stringResource(Res.string.waiting_title, names))
        }
        Belongings(climb = climb, sprites = sprites, actions = actions, onOpened = onOpened)
    }
}

/** What there is on the shelf and in the pockets, on a page that is about something else. */
@Composable
internal fun Belongings(
    climb: ClimbDomain,
    sprites: PixelSheet,
    actions: ClimbActions,
    onOpened: (opened: Opened) -> Unit,
) {
    HouseHeading(stringResource(Res.string.your_charms, climb.charms.size, climb.places)) {
        HandsButton { onOpened(Opened.Hands) }
    }
    CharmShelf(
        climb = climb,
        sprites = sprites,
        onOpened = { onOpened(Opened.Charm(it.charm)) },
        onMoved = actions.onMove,
    )
    HouseHeading(stringResource(Res.string.pockets))
    Pockets(
        modifier = Modifier.fillMaxWidth(),
        climb = climb,
        sprites = sprites,
        onOpened = { onOpened(Opened.Treat(it)) },
    )
}
