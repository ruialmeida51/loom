package com.eyther.lumbridge.games.nestguard.presentation.board

import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.createFontFamilyResolver
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import com.eyther.lumbridge.games.common.domain.chance.Dice
import com.eyther.lumbridge.games.common.presentation.effects.BoardLetters
import com.eyther.lumbridge.games.common.presentation.sound.GameSounds
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.nestguard.domain.battle.NestBattle
import com.eyther.lumbridge.games.nestguard.domain.model.LevelDomain
import com.eyther.lumbridge.games.nestguard.domain.model.NestProgressDomain
import com.eyther.lumbridge.games.nestguard.domain.model.PlaceDomain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.time.Duration

class NestSceneTest {
    private var held = true
    private var finished = false
    private val battle = NestBattle(
        place = PlaceDomain.Level(LevelDomain.entries.first()),
        progress = NestProgressDomain(),
        dice = Dice(seed = 1),
    )
    private val scene = NestScene(
        battle = battle,
        view = BoardView(sideways = false),
        sprites = SpriteSheet(emptyMap()),
        letters = BoardLetters(
            measurer = TextMeasurer(
                defaultFontFamilyResolver = createFontFamilyResolver(),
                defaultDensity = Density(1f),
                defaultLayoutDirection = LayoutDirection.Ltr,
            ),
            style = TextStyle.Default,
        ),
        sounds = GameSounds { _, _, _ -> },
        look = { BoardLook() },
        held = { held },
        finished = { finished },
        onPlayed = { emptyList() },
        onTapped = {},
    )

    @Test
    fun aPausedBattleRestsUntilAControlChangesIt() {
        scene.onFrame(FRAME)
        assertEquals(expected = Duration.INFINITE, actual = scene.restsFor)

        scene.showChange()
        assertEquals(expected = Duration.ZERO, actual = scene.restsFor)

        scene.onFrame(FRAME)
        assertEquals(expected = Duration.INFINITE, actual = scene.restsFor)
    }

    @Test
    fun anEndedBattleMovesOnUntilTheResultShowsAlsoWhilePaused() {
        lose()
        scene.onFrame(FRAME)
        assertEquals(expected = Duration.ZERO, actual = scene.restsFor)

        held = false
        finished = true
        assertEquals(expected = Duration.INFINITE, actual = scene.restsFor)
    }

    // Nobody guards the biscuits.
    private fun lose() {
        var frames = 0
        while (battle.over == null && frames < LONGEST) {
            battle.onNextWave()
            battle.onFrame(FRAME)
            frames++
        }
        assertNotNull(battle.over)
    }

    private companion object {
        const val FRAME = 1f / 30
        const val LONGEST = 30 * 600
    }
}
