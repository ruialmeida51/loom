package com.eyther.lumbridge.games.buttonbox.presentation

import com.eyther.lumbridge.games.buttonbox.domain.model.BoxThemeDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxToolDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.ButtonKindDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.KeepsakeDomain
import com.eyther.lumbridge.games.buttonbox.generated.resources.Res
import com.eyther.lumbridge.games.buttonbox.presentation.board.DOUBLE_PATCH
import com.eyther.lumbridge.games.buttonbox.presentation.board.DOUBLE_TIN
import com.eyther.lumbridge.games.buttonbox.presentation.board.KEY
import com.eyther.lumbridge.games.buttonbox.presentation.board.KNOT
import com.eyther.lumbridge.games.buttonbox.presentation.board.MOTH
import com.eyther.lumbridge.games.buttonbox.presentation.board.PATCH
import com.eyther.lumbridge.games.buttonbox.presentation.board.ShelfSprites
import com.eyther.lumbridge.games.buttonbox.presentation.board.TIN
import com.eyther.lumbridge.games.buttonbox.presentation.board.lining
import com.eyther.lumbridge.games.buttonbox.presentation.board.sprite
import com.eyther.lumbridge.games.buttonbox.presentation.components.BOX_SPRITES
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.test.runTest

/** Every piece, tool and keepsake is on the sheet. A name that is not stops the game. */
class PicturesTest {

    @Test
    fun everythingHasItsPicture() = runTest {
        assertEquals(emptySet(), names().toSet() - drawn())
    }

    private suspend fun drawn(): Set<String> =
        Res.readBytes("$BOX_SPRITES.txt").decodeToString().lines()
            .map { it.substringBefore(' ') }
            .toSet()

    private fun names(): List<String> = buildList {
        for (theme in BoxThemeDomain.entries) {
            add(theme.lining)
            addAll(ButtonKindDomain.entries.map { it.sprite(theme) })
        }
        addAll(BoxToolDomain.entries.map { it.sprite })
        addAll(KeepsakeDomain.entries.map { it.sprite })
        addAll(ShelfSprites)
        addAll(listOf(KNOT, MOTH, PATCH, DOUBLE_PATCH, TIN, DOUBLE_TIN, KEY))
    }
}
