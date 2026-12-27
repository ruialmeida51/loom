package com.eyther.lumbridge.core.presentation.components

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.core.presentation.theme.LoomColors
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.hazeEffect

// Scroll clearance for a 60 dp action with its surrounding content gap.
val FloatingActionContentPadding = 92.dp

private val AddFabSize = 60.dp
private val AddFabIconSize = 28.dp
private val GlassBlur = 16.dp
private const val GLASS_DEPTH = 0.25f
private const val GLASS_TINT = 0.78f // Lets what is behind show, and the plus still stand out.

// What the page's floating button blurs behind itself, given by the container that floats it.
internal val LocalFloatingGlass = staticCompositionLocalOf<HazeState?> { null }

/** The round plus: the one way to add something to a page. [label] is for screen readers. */
@Composable
fun AddFab(label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    GlassFab(
        modifier = modifier.size(AddFabSize).semantics { contentDescription = label },
        onClick = onClick,
    ) {
        LoomIcon(
            modifier = Modifier.size(AddFabIconSize),
            glyph = Glyph.PLUS,
            decorative = true,
            tint = MaterialTheme.colorScheme.onPrimaryContainer,
        )
    }
}

/**
 * Plannot's floating button: round, softly coloured frosted glass, so it covers less of the page.
 * It has no shadow, which would show through.
 */
@Composable
private fun GlassFab(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val glass = LocalFloatingGlass.current
    // The soft green alone is too faint on a page nearly as light.
    val colour = lerp(
        start = MaterialTheme.colorScheme.primaryContainer,
        stop = LoomColors.action,
        fraction = GLASS_DEPTH,
    )
    FloatingActionButton(
        modifier = modifier
            .clip(CircleShape)
            .then(
                if (glass == null) Modifier
                else {
                    Modifier.hazeEffect(
                        state = glass,
                        style = HazeStyle(
                            backgroundColor = MaterialTheme.colorScheme.background,
                            tint = null,
                            blurRadius = GlassBlur,
                            noiseFactor = 0f,
                        ),
                    )
                },
            ),
        onClick = onClick,
        shape = CircleShape,
        containerColor = if (glass == null) colour else colour.copy(alpha = GLASS_TINT),
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        elevation = FloatingActionButtonDefaults.elevation(
            defaultElevation = 0.dp,
            pressedElevation = 0.dp,
            focusedElevation = 0.dp,
            hoveredElevation = 0.dp,
        ),
        content = content,
    )
}
