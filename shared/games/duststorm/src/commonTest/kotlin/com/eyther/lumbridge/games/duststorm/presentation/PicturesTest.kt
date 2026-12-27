package com.eyther.lumbridge.games.duststorm.presentation

import com.eyther.lumbridge.games.duststorm.domain.model.StormBossDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormFindDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormHeroDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormIdeaDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormItemDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormLootDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormRoomDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormUpgradeDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormWeaponDomain
import com.eyther.lumbridge.games.duststorm.generated.resources.Res
import com.eyther.lumbridge.games.duststorm.presentation.board.BUTTON_SPRITE
import com.eyther.lumbridge.games.duststorm.presentation.board.CHEST_OPEN_SPRITE
import com.eyther.lumbridge.games.duststorm.presentation.board.CoverGuests
import com.eyther.lumbridge.games.duststorm.presentation.board.DAWN_SPRITE
import com.eyther.lumbridge.games.duststorm.presentation.board.POLISH_SPRITE
import com.eyther.lumbridge.games.duststorm.presentation.board.sprite
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageBitmapConfig
import androidx.compose.ui.graphics.colorspace.ColorSpaces
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSprite
import com.eyther.lumbridge.games.duststorm.presentation.board.StormSprites
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.test.runTest

/** Everything the game asks its sheet for is on it. A name that is not stops the game. */
class PicturesTest {

    @Test
    fun everythingHasItsPicture() = runTest {
        assertEquals(emptySet(), names().toSet() - drawn())
    }

    @Test
    fun theBoardHasItsPicturesInEveryRoom() = runTest {
        val anything = PixelSprite(corner = Zero, size = IntSize(1, 1), anchor = Zero)
        val sheet = PixelSheet(image = NoPicture, sprites = drawn().associateWith { anything })
        for (room in StormRoomDomain.entries) {
            for (hero in StormHeroDomain.entries) {
                for (bright in listOf(true, false)) {
                    StormSprites(sheet = sheet, room = room, hero = hero, bright = bright)
                }
            }
        }
    }

    private suspend fun drawn(): Set<String> =
        Res.readBytes("files/pixels/storm.txt").decodeToString().lines()
            .map { it.substringBefore(' ') }
            .toSet()

    private fun names(): List<String> = buildList {
        addAll(StormHeroDomain.entries.map { it.sprite })
        addAll(StormWeaponDomain.entries.map { it.sprite })
        addAll(StormItemDomain.entries.map { it.sprite })
        addAll(StormIdeaDomain.entries.map { it.sprite })
        addAll(StormUpgradeDomain.entries.map { it.sprite })
        addAll(StormLootDomain.entries.map { it.sprite })
        addAll(StormBossDomain.entries.map { it.sprite })
        addAll(StormRoomDomain.entries.map { it.sprite })
        addAll(StormFindDomain.entries.map { it.sprite })
        addAll(CoverGuests.map { (name) -> name })
        addAll(listOf(BUTTON_SPRITE, POLISH_SPRITE, CHEST_OPEN_SPRITE, DAWN_SPRITE))
    }
}

private val Zero = IntOffset.Zero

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
