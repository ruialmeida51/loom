package com.eyther.lumbridge.games.duststorm.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSprite
import com.eyther.lumbridge.games.common.presentation.sprites.drawPixels
import com.eyther.lumbridge.games.duststorm.domain.StormTuning
import com.eyther.lumbridge.games.duststorm.domain.model.StormBossDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormCompanyDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormHeroDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormItemDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormKindDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormLootDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormRoomDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormWeaponDomain
import com.eyther.lumbridge.games.duststorm.domain.night.StormFoe

private const val DECORATIONS = 4
private const val FLAMES = 3
private const val MARBLES = 3

/**
 * Everything the board draws, looked up once instead of by name on every frame.
 *
 * @param bright the room with its lights on.
 */
internal class StormSprites(
    private val sheet: PixelSheet,
    room: StormRoomDomain,
    hero: StormHeroDomain,
    bright: Boolean,
) {
    private val light = if (bright) "day" else "night"
    private val where = room.name.lowercase()
    private val foes = StormCompanyDomain.entries.associateWith { company ->
        StormKindDomain.entries.associateWith { kind ->
            frames("foe_${company.name.lowercase()}_${kind.look}")
        }
    }
    private val bosses = StormBossDomain.entries.associateWith { sheet[it.sprite] }
    private val loot = StormLootDomain.entries.associateWith { sheet[it.sprite] }
    private val items = StormItemDomain.entries.associateWith { sheet[it.sprite] }

    val hero = frames("hero_${hero.name.lowercase()}")
    val floor = sheet["floor_${where}_$light"]
    val decorations = List(DECORATIONS) { sheet["decor_${where}_${it}_$light"] }
    val flames = List(FLAMES) { sheet["flame_$it"] }
    val boxes = List(StormTuning.BOX_LOOKS) { sheet["box_$it"] }
    val marbles = List(MARBLES) { sheet["shot_marbles_$it"] }
    val smallCrumb = sheet["crumb_small"]
    val crumb = sheet["crumb_middle"]
    val bigCrumb = sheet["crumb_big"]
    val spines = sheet["shot_spines"]
    val toast = sheet["shot_toast"]
    val forks = sheet["shot_forks"]
    val hanger = sheet["shot_hanger"]
    val duck = sheet["duck"]
    val robot = sheet["robot"]
    val cushion = sheet[StormWeaponDomain.CUSHION.sprite]
    val pool = sheet["pool"]
    val evolvedPool = sheet["pool_evolved"]
    val cloud = sheet["cloud"]
    val evolvedCloud = sheet["cloud_evolved"]
    val spit = sheet["spit"]
    val crown = sheet["crown"]
    val pointer = sheet["pointer"]
    val shadow = sheet["shadow"]
    val bigShadow = sheet["shadow_big"]

    fun foe(foe: StormFoe): List<PixelSprite> =
        foes.getValue(foe.company).getValue(foe.kind)

    fun boss(boss: StormBossDomain): PixelSprite = bosses.getValue(boss)

    fun loot(loot: StormLootDomain): PixelSprite = this.loot.getValue(loot)

    fun item(item: StormItemDomain): PixelSprite = items.getValue(item)

    fun DrawScope.draw(
        sprite: PixelSprite,
        at: Offset,
        scale: Float = PIXEL,
        turn: Float = 0f,
        alpha: Float = 1f,
        flip: Boolean = false,
        tint: Color? = null,
    ) = drawPixels(
        sheet = sheet,
        sprite = sprite,
        at = at,
        scale = scale,
        turn = turn,
        alpha = alpha,
        flip = flip,
        tint = tint,
    )

    private fun frames(name: String): List<PixelSprite> =
        listOf(sheet["${name}_0"], sheet["${name}_1"])

    companion object {
        // How large one pixel of a drawing is on the board.
        const val PIXEL = 1.5f
    }
}

// A runner looks like the quick ones, and a wall is made of heavy ones.
private val StormKindDomain.look: String
    get() = when (this) {
        StormKindDomain.SLOW -> "slow"
        StormKindDomain.QUICK, StormKindDomain.RUNNER -> "quick"
        StormKindDomain.HEAVY, StormKindDomain.WALL -> "heavy"
        StormKindDomain.ZIGZAG -> "zigzag"
    }
