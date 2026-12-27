package com.eyther.lumbridge.games.duststorm.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.duststorm.domain.model.StormIdeaDomain
import com.eyther.lumbridge.games.duststorm.generated.resources.Res
import com.eyther.lumbridge.games.duststorm.generated.resources.idea_text
import com.eyther.lumbridge.games.duststorm.generated.resources.idea_title
import com.eyther.lumbridge.games.duststorm.presentation.board.sprite
import com.eyther.lumbridge.games.duststorm.presentation.text.doesText
import com.eyther.lumbridge.games.duststorm.presentation.text.nameText
import org.jetbrains.compose.resources.stringResource

/** Something that changes the whole night, for better and for worse. */
@Composable
internal fun IdeaPage(
    ideas: List<StormIdeaDomain>,
    sprites: PixelSheet,
    onIdea: (idea: StormIdeaDomain) -> Unit,
) {
    StormPanel(
        modifier = Modifier.testTag("storm_idea"),
        title = stringResource(Res.string.idea_title),
        text = stringResource(Res.string.idea_text),
        footer = {},
    ) {
        for (idea in ideas) {
            StormRow(
                modifier = Modifier.testTag("storm_pick"),
                title = stringResource(idea.nameText),
                text = stringResource(idea.doesText),
                onClick = { onIdea(idea) },
                picture = { StormPicture(sprites = sprites, name = idea.sprite) },
            )
        }
    }
}
