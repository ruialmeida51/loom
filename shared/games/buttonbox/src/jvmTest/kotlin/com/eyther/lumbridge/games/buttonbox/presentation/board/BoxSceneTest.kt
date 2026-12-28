package com.eyther.lumbridge.games.buttonbox.presentation.board

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageBitmapConfig
import androidx.compose.ui.graphics.colorspace.ColorSpaces
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.createFontFamilyResolver
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import com.eyther.lumbridge.games.buttonbox.domain.play.BoxDrawers
import com.eyther.lumbridge.games.buttonbox.domain.play.BoxPlay
import com.eyther.lumbridge.games.common.presentation.board.GameScene
import com.eyther.lumbridge.games.common.presentation.effects.BoardLetters
import com.eyther.lumbridge.games.common.presentation.sound.GameSounds
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Duration

class BoxSceneTest {
    private var round = BoxDrawers.open(number = 1, luck = 1)
    private var restedFrames = 0
    private val scene = BoxScene(
        start = round,
        sprites = PixelSheet(image = NoPicture, sprites = emptyMap()),
        letters = BoardLetters(
            measurer = TextMeasurer(
                defaultFontFamilyResolver = createFontFamilyResolver(),
                defaultDensity = Density(1f),
                defaultLayoutDirection = LayoutDirection.Ltr,
            ),
            style = TextStyle.Default,
        ),
        sounds = GameSounds { _, _, _ -> },
        shouts = listOf("Well done"),
        onPlay = { move ->
            BoxPlay(round).play(move).also { steps -> round = steps.last().round }
        },
        onShown = { _, resting -> if (resting) restedFrames++ },
    )

    @Test
    fun aMoveIsOnlyShownWhenAskedFor() {
        scene.onFrame(60f)
        assertEquals(expected = Duration.INFINITE, actual = scene.restsFor)

        scene.showHint()

        assertEquals(expected = GameScene.DRIFT, actual = scene.restsFor)
    }

    @Test
    fun aMoveEndsTheRestUntilEverythingHasLanded() {
        scene.showHint()
        scene.playForMe()
        assertEquals(expected = Duration.ZERO, actual = scene.restsFor)

        var frames = 0
        while (scene.restsFor == Duration.ZERO && frames < 1_200) {
            scene.onFrame(1f / 60)
            frames++
        }

        assertEquals(expected = 1, actual = restedFrames)
        assertTrue(frames in 30..1_100, "It took $frames frames")
        assertEquals(expected = Duration.INFINITE, actual = scene.restsFor)
    }
}

// A real one needs a screen, and nothing gets drawn here.
private object NoPicture : ImageBitmap {
    override val width = 1
    override val height = 1
    override val colorSpace = ColorSpaces.Srgb
    override val hasAlpha = true
    override val config = ImageBitmapConfig.Argb8888

    override fun readPixels(
        buffer: IntArray,
        startX: Int,
        startY: Int,
        width: Int,
        height: Int,
        bufferOffset: Int,
        stride: Int,
    ) = Unit

    override fun prepareToDraw() = Unit
}
