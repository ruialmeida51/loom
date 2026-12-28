package com.eyther.lumbridge.games.quietcolours.presentation.mapper

import androidx.compose.runtime.Composable
import com.eyther.lumbridge.games.quietcolours.domain.model.PictureTitleDomain
import com.eyther.lumbridge.games.quietcolours.generated.resources.Res
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_alley
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_aurora
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_autumn
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_bamboo
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_bathroom
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_behind_the_shed
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_big_plate
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_books
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_bouquet
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_button_tin
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_calm_explosion
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_canal
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_canyon
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_cardigan
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_carp
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_castle
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_ceiling
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_cove
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_doily
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_douro
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_dragon
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_falls
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_garden
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_glasshouse
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_good_tiles
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_harbour
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_irises
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_island
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_kitchen_floor
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_lake
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_lavender
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_library
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_lighthouse
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_lotus
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_microscope
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_moon_garden
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_nobody_mows
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_onsen
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_pagoda
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_peonies
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_pond
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_poppies
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_rain
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_reef
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_ribeira
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_roof_tiles
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_stairwell
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_street
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_terraces
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_too_many_plates
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_torii
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_tram
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_tulips
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_viaduct
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_village
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_wallpaper
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_weeds
import com.eyther.lumbridge.games.quietcolours.generated.resources.title_wisteria
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun PictureTitleDomain.getString(): String = stringResource(toStringResource())

private fun PictureTitleDomain.toStringResource(): StringResource = when (this) {
    PictureTitleDomain.LAKE -> Res.string.title_lake
    PictureTitleDomain.AURORA -> Res.string.title_aurora
    PictureTitleDomain.ISLAND -> Res.string.title_island
    PictureTitleDomain.GARDEN -> Res.string.title_garden
    PictureTitleDomain.TRAM -> Res.string.title_tram
    PictureTitleDomain.COVE -> Res.string.title_cove
    PictureTitleDomain.LAVENDER -> Res.string.title_lavender
    PictureTitleDomain.LIGHTHOUSE -> Res.string.title_lighthouse
    PictureTitleDomain.LIBRARY -> Res.string.title_library
    PictureTitleDomain.CANYON -> Res.string.title_canyon
    PictureTitleDomain.TULIPS -> Res.string.title_tulips
    PictureTitleDomain.AUTUMN -> Res.string.title_autumn
    PictureTitleDomain.PAGODA -> Res.string.title_pagoda
    PictureTitleDomain.TORII -> Res.string.title_torii
    PictureTitleDomain.ALLEY -> Res.string.title_alley
    PictureTitleDomain.CARP -> Res.string.title_carp
    PictureTitleDomain.VILLAGE -> Res.string.title_village
    PictureTitleDomain.CASTLE -> Res.string.title_castle
    PictureTitleDomain.TERRACES -> Res.string.title_terraces
    PictureTitleDomain.FALLS -> Res.string.title_falls
    PictureTitleDomain.POPPIES -> Res.string.title_poppies
    PictureTitleDomain.DOURO -> Res.string.title_douro
    PictureTitleDomain.BOUQUET -> Res.string.title_bouquet
    PictureTitleDomain.IRISES -> Res.string.title_irises
    PictureTitleDomain.RIBEIRA -> Res.string.title_ribeira
    PictureTitleDomain.WISTERIA -> Res.string.title_wisteria
    PictureTitleDomain.CANAL -> Res.string.title_canal
    PictureTitleDomain.LOTUS -> Res.string.title_lotus
    PictureTitleDomain.VIADUCT -> Res.string.title_viaduct
    PictureTitleDomain.BAMBOO -> Res.string.title_bamboo
    PictureTitleDomain.HARBOUR -> Res.string.title_harbour
    PictureTitleDomain.PEONIES -> Res.string.title_peonies
    PictureTitleDomain.STREET -> Res.string.title_street
    PictureTitleDomain.ONSEN -> Res.string.title_onsen
    PictureTitleDomain.BOOKS -> Res.string.title_books
    PictureTitleDomain.REEF -> Res.string.title_reef
    PictureTitleDomain.RAIN -> Res.string.title_rain
    PictureTitleDomain.GLASSHOUSE -> Res.string.title_glasshouse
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
