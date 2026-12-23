package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.KeepsakeDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.found_many
import com.eyther.lumbridge.games.upstairs.generated.resources.found_many_text
import com.eyther.lumbridge.games.upstairs.generated.resources.found_one
import com.eyther.lumbridge.games.upstairs.generated.resources.found_one_text
import com.eyther.lumbridge.games.upstairs.generated.resources.take_it
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun FindPage(
    keepsakes: List<KeepsakeDomain>,
    climb: ClimbDomain,
    sprites: SpriteSheet,
    onFound: (keepsake: KeepsakeDomain) -> Unit,
) {
    val only = keepsakes.singleOrNull()
    val takeIt: (@Composable ColumnScope.() -> Unit)? = only?.let { keepsake ->
        {
            LoomButton(
                modifier = Modifier.fillMaxWidth().testTag("stairs_take_it"),
                text = stringResource(Res.string.take_it),
                onClick = { onFound(keepsake) },
            )
        }
    }
    HousePage(
        floor = climb.floor,
        sprites = sprites,
        title = stringResource(if (only != null) Res.string.found_one else Res.string.found_many),
        text = stringResource(
            if (only != null) Res.string.found_one_text else Res.string.found_many_text,
        ),
        actions = takeIt,
    ) {
        for (keepsake in keepsakes) {
            KeepsakeRow(keepsake = keepsake, sprites = sprites, onClick = { onFound(keepsake) })
        }
    }
}
