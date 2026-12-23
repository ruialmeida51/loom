package com.eyther.lumbridge.games.buttonbox.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.games.buttonbox.domain.BoxTuning
import com.eyther.lumbridge.games.buttonbox.generated.resources.Res
import com.eyther.lumbridge.games.buttonbox.generated.resources.jar
import com.eyther.lumbridge.games.buttonbox.presentation.board.sprite
import com.eyther.lumbridge.games.buttonbox.presentation.text.text
import com.eyther.lumbridge.games.common.presentation.components.FloatingControlSize
import com.eyther.lumbridge.games.common.presentation.components.FloatingSurface
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteImage
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite
import org.jetbrains.compose.resources.stringResource

private const val SPAN = 52f
private val BarHeight = 6.dp
private val BarColour = Color(0xFFF0BE45)

/** How full the jar is. A full one brings a tool. */
@Composable
internal fun JarPill(buttons: Int, sprites: SpriteSheet) {
    val inside = buttons % BoxTuning.JAR
    val label = stringResource(Res.string.jar, inside, BoxTuning.JAR)
    FloatingSurface(
        Modifier
            .fillMaxWidth()
            .height(FloatingControlSize)
            .clearAndSetSemantics { contentDescription = label },
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SpriteImage(modifier = Modifier.size(28.dp), span = SPAN) { middle ->
                drawSprite(sprite = sprites["jar"], at = middle)
            }
            Box(
                Modifier
                    .weight(1f)
                    .height(BarHeight)
                    .background(
                        color = MaterialTheme.colorScheme.outlineVariant,
                        shape = CircleShape,
                    ),
            ) {
                Box(
                    Modifier
                        .fillMaxWidth(inside / BoxTuning.JAR.toFloat())
                        .height(BarHeight)
                        .background(color = BarColour, shape = CircleShape),
                )
            }
            Text(
                text = (buttons / BoxTuning.JAR).toString(),
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
}
