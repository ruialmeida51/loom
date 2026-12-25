package com.eyther.lumbridge.core.presentation.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LoomSemanticColorsTest {
    private val palettes = listOf(LoomLightSemanticColors, LoomDarkSemanticColors)

    @Test
    fun buttonTextIsReadableInLightAndDark() {
        palettes.forEach { colors ->
            assertContrast(ink = colors.onAction, fill = colors.action, minimum = 4.5f)
            assertContrast(ink = colors.onAction, fill = colors.destructiveAction, minimum = 4.5f)
        }
    }

    @Test
    fun everyToneIsReadableInItsOwnInk() {
        palettes.forEach { colors ->
            colors.tones.values.forEach { tone ->
                assertContrast(ink = tone.content, fill = tone.container, minimum = 4.5f)
            }
        }
    }

    @Test
    fun peopleKeepTheSameReadableColourInLightAndDark() {
        assertEquals(LoomLightSemanticColors.members, LoomDarkSemanticColors.members)
        // Initials are large and bold, so the large-text minimum applies.
        palettes.forEach { colors ->
            colors.members.forEach { member ->
                assertContrast(ink = colors.onMember, fill = member, minimum = 3f)
            }
        }
    }

    @Test
    fun outlinesOfControlsStandOutFromWhatIsBehindThem() {
        listOf(LoomLightColorScheme, LoomDarkColorScheme).forEach { colors ->
            listOf(colors.surface, colors.surfaceContainerLow).forEach { ground ->
                assertContrast(ink = colors.outline, fill = ground, minimum = 3f)
            }
        }
    }

    private fun assertContrast(ink: Color, fill: Color, minimum: Float) {
        val lighter = maxOf(ink.luminance(), fill.luminance())
        val darker = minOf(ink.luminance(), fill.luminance())
        val contrast = (lighter + 0.05f) / (darker + 0.05f)
        assertTrue(contrast >= minimum, "$ink on $fill has a contrast of only $contrast")
    }
}
