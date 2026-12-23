package com.eyther.lumbridge.games.upstairs.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite
import com.eyther.lumbridge.games.upstairs.domain.model.CardDomain
import com.eyther.lumbridge.games.upstairs.domain.model.DoorDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HeroDomain
import com.eyther.lumbridge.games.upstairs.domain.model.KeepsakeDomain
import com.eyther.lumbridge.games.upstairs.presentation.text.name

/** One drawing and how large it is, so that different ones sit well side by side. */
internal data class Picture(val sprite: String, val scale: Float = 1f)

internal fun DrawScope.drawPicture(
    sprites: SpriteSheet,
    picture: Picture,
    at: Offset,
    scale: Float = 1f,
    alpha: Float = 1f,
    tint: Color? = null,
) = drawSprite(
    sprite = sprites[picture.sprite],
    at = at,
    scale = picture.scale * scale,
    alpha = alpha,
    tint = tint,
)

internal val HeroDomain.picture: Picture
    get() = Picture(sprite = name.lowercase(), scale = 1.05f)

internal val CardDomain.picture: Picture
    get() = when (this) {
        CardDomain.LID_ON, CardDomain.POUR -> HeroDomain.PIP.picture
        CardDomain.BOIL_OVER, CardDomain.WHISTLE, CardDomain.SCALD -> Picture("steam")
        CardDomain.SECOND_CUP, CardDomain.KETTLE_SONG -> Picture("mug")
        CardDomain.POKE, CardDomain.CACTUS_HUG, CardDomain.REPOT, CardDomain.GROW ->
            HeroDomain.MOSS.picture
        CardDomain.NEEDLES, CardDomain.THORNS -> Picture("spines")
        CardDomain.BULB, CardDomain.DAZZLE, CardDomain.SHADE -> HeroDomain.WICK.picture
        CardDomain.SPOTLIGHT, CardDomain.TERRIBLE_IDEA -> Picture("beam")
        CardDomain.LONG_STARE -> Picture("eye")
        CardDomain.SWISH, CardDomain.BROOMSTICK -> HeroDomain.BRAM.picture
        CardDomain.DUSTPAN, CardDomain.CLEANING_SPREE, CardDomain.TIDY_HAND -> Picture("pan")
        CardDomain.UNDER_THE_RUG -> Picture("rug")
        CardDomain.ODD_PAIR -> Picture(sprite = "sock", scale = SMALL_FOE)
        CardDomain.FLUFF -> Picture(sprite = "bunny", scale = SMALL_FOE)
    }

internal val KeepsakeDomain.picture: Picture
    get() = when (this) {
        KeepsakeDomain.WOODEN_SPOON -> Picture("item_spoon")
        KeepsakeDomain.ODD_SOCK -> Picture(sprite = "sock", scale = SMALL_FOE)
        KeepsakeDomain.EGG_TIMER -> Picture("timer")
        KeepsakeDomain.CRACKED_MUG -> Picture("mug")
        KeepsakeDomain.FRIDGE_MAGNET -> Picture("item_magnet")
        KeepsakeDomain.SKELETON_KEY -> Picture("key")
        KeepsakeDomain.MUSIC_BOX -> Picture("music")
        KeepsakeDomain.RUBBER_BAND -> Picture("band")
        KeepsakeDomain.ARCADE_TOKEN -> Picture("token")
        KeepsakeDomain.GHOST_PEPPER -> Picture("pepper")
        KeepsakeDomain.PAPER_CLIP -> Picture("clip")
        KeepsakeDomain.BLACK_CANDLE -> Picture("candle")
        KeepsakeDomain.OLD_PHOTOGRAPH -> Picture("photo")
        KeepsakeDomain.JAM_JAR -> Picture("jam")
        KeepsakeDomain.MAGNIFYING_GLASS -> Picture("glass")
        KeepsakeDomain.SERVANTS_BELL -> Picture(sprite = "gear_bell", scale = BELL)
        KeepsakeDomain.SOMEBODYS_TOOTH -> Picture("tooth")
    }

// What stands behind the door. The others are drawn as eyes in the dark.
internal val DoorDomain.picture: Picture?
    get() = when (this) {
        DoorDomain.TEA -> Picture("mug")
        DoorDomain.COFFIN -> Picture("coffin")
        DoorDomain.WORKBENCH -> Picture("item_spoon")
        DoorDomain.SWAP_TABLE -> Picture(sprite = "button", scale = BUTTON)
        DoorDomain.PLAIN, DoorDomain.BREATHING, DoorDomain.AJAR, DoorDomain.BOSS -> null
    }

private const val SMALL_FOE = 1.15f
private const val BUTTON = 1.8f
private const val BELL = 1.7f
