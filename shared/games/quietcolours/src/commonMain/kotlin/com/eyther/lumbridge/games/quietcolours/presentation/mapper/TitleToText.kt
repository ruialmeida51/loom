package com.eyther.lumbridge.games.quietcolours.presentation.mapper

import androidx.compose.runtime.Composable
import com.eyther.lumbridge.games.quietcolours.domain.model.PictureTitleDomain
import com.eyther.lumbridge.games.quietcolours.generated.resources.Res
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_bathroom
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_behind_the_shed
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_big_bloom
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_big_plate
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_brick_plants
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_button_tin
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_calm_explosion
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_cardigan
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_ceiling
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_christmas
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_cow_case
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_doily
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_dragon
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_forest_nap
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_frog_band
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_frog_wizard
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_ghost_night
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_good_dog
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_good_tiles
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_hot_spring
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_kitchen_floor
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_last_coin
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_microscope
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_moon_garden
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_mushroom_house
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_nobody_mows
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_noodle_shop
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_octopus_tea
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_otters
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_plant_shelf
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_pond
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_roof_tiles
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_stairwell
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_street
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_teatime
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_too_many_plates
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_tree_house
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_wallpaper
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_weeds
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_whale_village
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_windowsill
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun PictureTitleDomain.getString(): String = stringResource(toStringResource())

private fun PictureTitleDomain.toStringResource(): StringResource = when (this) {
    PictureTitleDomain.TEATIME -> Res.string.title_teatime
    PictureTitleDomain.WINDOWSILL -> Res.string.title_windowsill
    PictureTitleDomain.STREET -> Res.string.title_street
    PictureTitleDomain.PLANT_SHELF -> Res.string.title_plant_shelf
    PictureTitleDomain.BIG_BLOOM -> Res.string.title_big_bloom
    PictureTitleDomain.GHOST_NIGHT -> Res.string.title_ghost_night
    PictureTitleDomain.HOT_SPRING -> Res.string.title_hot_spring
    PictureTitleDomain.LAST_COIN -> Res.string.title_last_coin
    PictureTitleDomain.FROG_WIZARD -> Res.string.title_frog_wizard
    PictureTitleDomain.GOOD_DOG -> Res.string.title_good_dog
    PictureTitleDomain.CHRISTMAS -> Res.string.title_christmas
    PictureTitleDomain.BRICK_PLANTS -> Res.string.title_brick_plants
    PictureTitleDomain.COW_CASE -> Res.string.title_cow_case
    PictureTitleDomain.FOREST_NAP -> Res.string.title_forest_nap
    PictureTitleDomain.FROG_BAND -> Res.string.title_frog_band
    PictureTitleDomain.OTTERS -> Res.string.title_otters
    PictureTitleDomain.MUSHROOM_HOUSE -> Res.string.title_mushroom_house
    PictureTitleDomain.WHALE_VILLAGE -> Res.string.title_whale_village
    PictureTitleDomain.NOODLE_SHOP -> Res.string.title_noodle_shop
    PictureTitleDomain.OCTOPUS_TEA -> Res.string.title_octopus_tea
    PictureTitleDomain.TREE_HOUSE -> Res.string.title_tree_house
    PictureTitleDomain.CEILING -> Res.string.title_ceiling
    PictureTitleDomain.CALM_EXPLOSION -> Res.string.title_calm_explosion
    PictureTitleDomain.BIG_PLATE -> Res.string.title_big_plate
    PictureTitleDomain.DOILY -> Res.string.title_doily
    PictureTitleDomain.KITCHEN_FLOOR -> Res.string.title_kitchen_floor
    PictureTitleDomain.BATHROOM -> Res.string.title_bathroom
    PictureTitleDomain.GOOD_TILES -> Res.string.title_good_tiles
    PictureTitleDomain.STAIRWELL -> Res.string.title_stairwell
    PictureTitleDomain.DRAGON -> Res.string.title_dragon
    PictureTitleDomain.WALLPAPER -> Res.string.title_wallpaper
    PictureTitleDomain.CARDIGAN -> Res.string.title_cardigan
    PictureTitleDomain.ROOF_TILES -> Res.string.title_roof_tiles
    PictureTitleDomain.BEHIND_THE_SHED -> Res.string.title_behind_the_shed
    PictureTitleDomain.WEEDS -> Res.string.title_weeds
    PictureTitleDomain.NOBODY_MOWS -> Res.string.title_nobody_mows
    PictureTitleDomain.MOON_GARDEN -> Res.string.title_moon_garden
    PictureTitleDomain.BUTTON_TIN -> Res.string.title_button_tin
    PictureTitleDomain.POND -> Res.string.title_pond
    PictureTitleDomain.MICROSCOPE -> Res.string.title_microscope
    PictureTitleDomain.TOO_MANY_PLATES -> Res.string.title_too_many_plates
}
