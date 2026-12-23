package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.OddRoomDomain
import com.eyther.lumbridge.games.upstairs.presentation.text.choiceTexts
import com.eyther.lumbridge.games.upstairs.presentation.text.does
import com.eyther.lumbridge.games.upstairs.presentation.text.name
import com.eyther.lumbridge.games.upstairs.presentation.text.text
import com.eyther.lumbridge.games.upstairs.presentation.text.titleText
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun OddPage(
    room: OddRoomDomain,
    climb: ClimbDomain,
    sprites: SpriteSheet,
    onChosen: (choice: Int) -> Unit,
) {
    HousePage(
        floor = climb.floor,
        sprites = sprites,
        title = stringResource(room.titleText),
        text = stringResource(room.text),
    ) {
        room.choiceTexts.forEachIndexed { index, choice ->
            HouseRow(
                modifier = Modifier.testTag("stairs_choice_$index"),
                name = stringResource(choice.name),
                text = stringResource(choice.does),
                onClick = { onChosen(index) },
            )
        }
    }
}
