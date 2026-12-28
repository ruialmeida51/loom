package com.eyther.lumbridge.games.buttonbox.presentation.text

import com.eyther.lumbridge.games.buttonbox.domain.model.ShopPieceDomain
import com.eyther.lumbridge.games.buttonbox.generated.resources.Res
import com.eyther.lumbridge.games.buttonbox.generated.resources.shop_cat
import com.eyther.lumbridge.games.buttonbox.generated.resources.shop_cat_story
import com.eyther.lumbridge.games.buttonbox.generated.resources.shop_counter
import com.eyther.lumbridge.games.buttonbox.generated.resources.shop_counter_story
import com.eyther.lumbridge.games.buttonbox.generated.resources.shop_customer
import com.eyther.lumbridge.games.buttonbox.generated.resources.shop_customer_story
import com.eyther.lumbridge.games.buttonbox.generated.resources.shop_drawers
import com.eyther.lumbridge.games.buttonbox.generated.resources.shop_drawers_story
import com.eyther.lumbridge.games.buttonbox.generated.resources.shop_fabrics
import com.eyther.lumbridge.games.buttonbox.generated.resources.shop_fabrics_story
import com.eyther.lumbridge.games.buttonbox.generated.resources.shop_floor
import com.eyther.lumbridge.games.buttonbox.generated.resources.shop_floor_story
import com.eyther.lumbridge.games.buttonbox.generated.resources.shop_lamp
import com.eyther.lumbridge.games.buttonbox.generated.resources.shop_lamp_story
import com.eyther.lumbridge.games.buttonbox.generated.resources.shop_machine
import com.eyther.lumbridge.games.buttonbox.generated.resources.shop_machine_story
import com.eyther.lumbridge.games.buttonbox.generated.resources.shop_mannequin
import com.eyther.lumbridge.games.buttonbox.generated.resources.shop_mannequin_story
import com.eyther.lumbridge.games.buttonbox.generated.resources.shop_plant
import com.eyther.lumbridge.games.buttonbox.generated.resources.shop_plant_story
import com.eyther.lumbridge.games.buttonbox.generated.resources.shop_wallpaper
import com.eyther.lumbridge.games.buttonbox.generated.resources.shop_wallpaper_story
import com.eyther.lumbridge.games.buttonbox.generated.resources.shop_window
import com.eyther.lumbridge.games.buttonbox.generated.resources.shop_window_story
import org.jetbrains.compose.resources.StringResource

internal val ShopPieceDomain.nameText: StringResource
    get() = when (this) {
        ShopPieceDomain.WINDOW -> Res.string.shop_window
        ShopPieceDomain.LAMP -> Res.string.shop_lamp
        ShopPieceDomain.WALLPAPER -> Res.string.shop_wallpaper
        ShopPieceDomain.FLOOR -> Res.string.shop_floor
        ShopPieceDomain.COUNTER -> Res.string.shop_counter
        ShopPieceDomain.DRAWERS -> Res.string.shop_drawers
        ShopPieceDomain.CAT -> Res.string.shop_cat
        ShopPieceDomain.FABRICS -> Res.string.shop_fabrics
        ShopPieceDomain.MACHINE -> Res.string.shop_machine
        ShopPieceDomain.PLANT -> Res.string.shop_plant
        ShopPieceDomain.MANNEQUIN -> Res.string.shop_mannequin
        ShopPieceDomain.CUSTOMER -> Res.string.shop_customer
    }

internal val ShopPieceDomain.storyText: StringResource
    get() = when (this) {
        ShopPieceDomain.WINDOW -> Res.string.shop_window_story
        ShopPieceDomain.LAMP -> Res.string.shop_lamp_story
        ShopPieceDomain.WALLPAPER -> Res.string.shop_wallpaper_story
        ShopPieceDomain.FLOOR -> Res.string.shop_floor_story
        ShopPieceDomain.COUNTER -> Res.string.shop_counter_story
        ShopPieceDomain.DRAWERS -> Res.string.shop_drawers_story
        ShopPieceDomain.CAT -> Res.string.shop_cat_story
        ShopPieceDomain.FABRICS -> Res.string.shop_fabrics_story
        ShopPieceDomain.MACHINE -> Res.string.shop_machine_story
        ShopPieceDomain.PLANT -> Res.string.shop_plant_story
        ShopPieceDomain.MANNEQUIN -> Res.string.shop_mannequin_story
        ShopPieceDomain.CUSTOMER -> Res.string.shop_customer_story
    }
