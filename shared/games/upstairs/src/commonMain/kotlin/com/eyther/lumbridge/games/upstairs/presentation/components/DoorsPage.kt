package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.common.presentation.board.BoardMargins
import com.eyther.lumbridge.games.common.presentation.board.GameBoard
import com.eyther.lumbridge.games.common.presentation.board.OnBoard
import com.eyther.lumbridge.games.common.presentation.board.PlayArea
import com.eyther.lumbridge.games.common.presentation.effects.rememberBoardLetters
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.upstairs.domain.StairsTuning
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.DoorDomain
import com.eyther.lumbridge.games.upstairs.domain.model.UnlockDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.door_label
import com.eyther.lumbridge.games.upstairs.generated.resources.first_note
import com.eyther.lumbridge.games.upstairs.generated.resources.floor_higher_note
import com.eyther.lumbridge.games.upstairs.generated.resources.unlocked_now
import com.eyther.lumbridge.games.upstairs.presentation.board.BossDoor
import com.eyther.lumbridge.games.upstairs.presentation.board.DoorsScene
import com.eyther.lumbridge.games.upstairs.presentation.board.RoomDrawing
import com.eyther.lumbridge.games.upstairs.presentation.board.doorPlace
import com.eyther.lumbridge.games.upstairs.presentation.text.floorName
import com.eyther.lumbridge.games.upstairs.presentation.text.nameText
import com.eyther.lumbridge.games.upstairs.presentation.text.text
import kotlin.math.floor
import org.jetbrains.compose.resources.stringResource

private val WallArea = PlayArea(top = 82f, bottom = 790f)
private val StatusHeight = 96.dp
private val DoorSize = 78.dp

/** The doors of this floor. Picking one opens it. */
@Composable
internal fun DoorsPage(
    climb: ClimbDomain,
    sprites: SpriteSheet,
    unlocked: List<UnlockDomain>,
    paused: Boolean,
    onDoor: (lane: Int) -> Unit,
    onPause: () -> Unit,
    onCards: () -> Unit,
) {
    val insets = WindowInsets.safeDrawing.asPaddingValues()
    val margins = BoardMargins(
        above = insets.calculateTopPadding() + StatusHeight,
        below = insets.calculateBottomPadding(),
    )
    val names = DoorDomain.entries.associateWith { stringResource(it.nameText) }
    val boss = StairsTuning.Bosses[climb.floor % StairsTuning.Bosses.size]
    // Nobody knows who it is until they stand in front of the door.
    val bossName = stringResource(if (climb.atBoss) boss.nameText else DoorDomain.BOSS.nameText)
    val letters = rememberBoardLetters()
    val scene = remember(climb, sprites, letters, bossName) {
        DoorsScene(
            climb = climb,
            sprites = sprites,
            room = RoomDrawing(floor = climb.floor, sprites = sprites),
            names = names,
            bossName = bossName,
            letters = letters,
        )
    }
    Box(Modifier.fillMaxSize().testTag("stairs_doors")) {
        GameBoard(
            modifier = Modifier.fillMaxSize(),
            scene = scene,
            playArea = WallArea,
            margins = margins,
            running = !paused,
        )
        if (climb.atBoss) {
            Door(label = bossName, lane = 1, at = BossDoor, margins = margins, onDoor = onDoor)
        } else {
            climb.rooms[climb.row].forEachIndexed { lane, door ->
                if (!climb.canOpen(row = climb.row, lane = lane)) return@forEachIndexed
                Door(
                    label = stringResource(Res.string.door_label, names.getValue(door), lane + 1),
                    lane = lane,
                    at = doorPlace(row = climb.row, lane = lane),
                    margins = margins,
                    onDoor = onDoor,
                )
            }
        }
        ClimbStatus(
            modifier = Modifier.align(Alignment.TopCenter),
            climb = climb,
            life = climb.life,
            sprites = sprites,
            onPause = onPause,
            onCards = onCards,
        )
        HouseNote(
            modifier = Modifier.align(Alignment.BottomCenter),
            climb = climb,
            unlocked = unlocked,
        )
    }
}

@Composable
private fun Door(
    label: String,
    lane: Int,
    at: Offset,
    margins: BoardMargins,
    onDoor: (lane: Int) -> Unit,
) {
    OnBoard(at = at, playArea = WallArea, margins = margins) {
        Box(
            Modifier
                .size(DoorSize)
                .clip(MaterialTheme.shapes.large)
                .clickable(role = Role.Button) { onDoor(lane) }
                .testTag("stairs_door_$lane")
                .semantics { contentDescription = label },
        )
    }
}

/** The house says something on every new floor, and when it gives something up. */
@Composable
private fun HouseNote(
    climb: ClimbDomain,
    unlocked: List<UnlockDomain>,
    modifier: Modifier = Modifier,
) {
    val text = when {
        unlocked.isNotEmpty() -> stringResource(
            Res.string.unlocked_now,
            unlocked.map { stringResource(it.nameText) }.joinToString(", "),
        )
        climb.row > 0 -> return
        climb.floor == 0 -> stringResource(Res.string.first_note)
        climb.floor < StairsTuning.FLOORS_IN_STORY -> floorName(climb.floor)
        else -> stringResource(Res.string.floor_higher_note, climb.floor + 1)
    }
    Text(
        modifier = modifier
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(LoomSpacing.content)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .padding(horizontal = LoomSpacing.content, vertical = LoomSpacing.small),
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
    )
}
