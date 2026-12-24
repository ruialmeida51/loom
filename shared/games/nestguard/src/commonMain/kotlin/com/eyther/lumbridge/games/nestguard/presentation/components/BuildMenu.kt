package com.eyther.lumbridge.games.nestguard.presentation.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteImage
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.nestguard.domain.model.HelperDomain
import com.eyther.lumbridge.games.nestguard.generated.resources.Res
import com.eyther.lumbridge.games.nestguard.generated.resources.build_label
import com.eyther.lumbridge.games.nestguard.presentation.board.colour
import com.eyther.lumbridge.games.nestguard.presentation.board.drawHelper
import com.eyther.lumbridge.games.nestguard.presentation.text.jobText
import com.eyther.lumbridge.games.nestguard.presentation.text.nameText
import com.eyther.lumbridge.games.nestguard.presentation.viewmodel.contracts.BuildOffer
import org.jetbrains.compose.resources.stringResource

/** @param onPressed the helper a finger rests on, whose reach is then the only one shown. */
@Composable
internal fun BuildMenu(
    offers: List<BuildOffer>,
    facing: Float?,
    sprites: SpriteSheet,
    onBuild: (helper: HelperDomain) -> Unit,
    onPressed: (helper: HelperDomain?) -> Unit,
) {
    SpotMenu(modifier = Modifier.testTag("nest_build_menu"), facing = facing) {
        for (offer in offers) {
            val helper = offer.helper
            SpotChoiceButton(
                modifier = Modifier.testTag("nest_build_${helper.name.lowercase()}"),
                label = stringResource(
                    Res.string.build_label,
                    stringResource(helper.nameText),
                    offer.price,
                    stringResource(helper.jobText),
                ),
                colour = helper.colour,
                onClick = { onBuild(helper) },
                enabled = offer.affordable,
                onPressed = { pressed -> onPressed(if (pressed) helper else null) },
                price = {
                    ButtonCount(
                        sprites = sprites,
                        buttons = offer.price,
                        size = 14.dp,
                        style = MaterialTheme.typography.labelLarge,
                    )
                },
            ) {
                SpriteImage(modifier = Modifier.size(ChoiceSize), span = 58f) { middle ->
                    drawHelper(sprites = sprites, helper = helper, at = middle, scale = 1f)
                }
            }
        }
    }
}
