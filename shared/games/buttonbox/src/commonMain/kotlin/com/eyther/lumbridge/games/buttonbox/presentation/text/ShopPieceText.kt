package com.eyther.lumbridge.games.buttonbox.presentation.text

import com.eyther.lumbridge.games.buttonbox.domain.model.RoomDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.ShopPieceDomain
import com.eyther.lumbridge.games.buttonbox.generated.resources.Res
import com.eyther.lumbridge.games.buttonbox.generated.resources.room
import com.eyther.lumbridge.games.buttonbox.generated.resources.room_back
import com.eyther.lumbridge.games.buttonbox.generated.resources.room_boards
import com.eyther.lumbridge.games.buttonbox.generated.resources.room_boards_story
import com.eyther.lumbridge.games.buttonbox.generated.resources.room_iron
import com.eyther.lumbridge.games.buttonbox.generated.resources.room_iron_story
import com.eyther.lumbridge.games.buttonbox.generated.resources.room_name
import com.eyther.lumbridge.games.buttonbox.generated.resources.room_next
import com.eyther.lumbridge.games.buttonbox.generated.resources.room_patterns
import com.eyther.lumbridge.games.buttonbox.generated.resources.room_patterns_story
import com.eyther.lumbridge.games.buttonbox.generated.resources.room_radio
import com.eyther.lumbridge.games.buttonbox.generated.resources.room_radio_story
import com.eyther.lumbridge.games.buttonbox.generated.resources.room_rail
import com.eyther.lumbridge.games.buttonbox.generated.resources.room_rail_story
import com.eyther.lumbridge.games.buttonbox.generated.resources.room_skylight
import com.eyther.lumbridge.games.buttonbox.generated.resources.room_skylight_story
import com.eyther.lumbridge.games.buttonbox.generated.resources.room_swan
import com.eyther.lumbridge.games.buttonbox.generated.resources.room_swan_story
import com.eyther.lumbridge.games.buttonbox.generated.resources.room_table
import com.eyther.lumbridge.games.buttonbox.generated.resources.room_table_story
import com.eyther.lumbridge.games.buttonbox.generated.resources.room_tenant
import com.eyther.lumbridge.games.buttonbox.generated.resources.room_tenant_story
import com.eyther.lumbridge.games.buttonbox.generated.resources.room_threads
import com.eyther.lumbridge.games.buttonbox.generated.resources.room_threads_story
import com.eyther.lumbridge.games.buttonbox.generated.resources.room_walls
import com.eyther.lumbridge.games.buttonbox.generated.resources.room_walls_story
import com.eyther.lumbridge.games.buttonbox.generated.resources.room_wardrobe
import com.eyther.lumbridge.games.buttonbox.generated.resources.room_wardrobe_story
import com.eyther.lumbridge.games.buttonbox.generated.resources.shop
import com.eyther.lumbridge.games.buttonbox.generated.resources.shop_back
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
import com.eyther.lumbridge.games.buttonbox.generated.resources.shop_name
import com.eyther.lumbridge.games.buttonbox.generated.resources.shop_next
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
        ShopPieceDomain.TABLE -> Res.string.room_table
        ShopPieceDomain.SKYLIGHT -> Res.string.room_skylight
        ShopPieceDomain.WALLS -> Res.string.room_walls
        ShopPieceDomain.THREADS -> Res.string.room_threads
        ShopPieceDomain.BOARDS -> Res.string.room_boards
        ShopPieceDomain.RAIL -> Res.string.room_rail
        ShopPieceDomain.IRON -> Res.string.room_iron
        ShopPieceDomain.PATTERNS -> Res.string.room_patterns
        ShopPieceDomain.RADIO -> Res.string.room_radio
        ShopPieceDomain.SWAN -> Res.string.room_swan
        ShopPieceDomain.WARDROBE -> Res.string.room_wardrobe
        ShopPieceDomain.TENANT -> Res.string.room_tenant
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
        ShopPieceDomain.TABLE -> Res.string.room_table_story
        ShopPieceDomain.SKYLIGHT -> Res.string.room_skylight_story
        ShopPieceDomain.WALLS -> Res.string.room_walls_story
        ShopPieceDomain.THREADS -> Res.string.room_threads_story
        ShopPieceDomain.BOARDS -> Res.string.room_boards_story
        ShopPieceDomain.RAIL -> Res.string.room_rail_story
        ShopPieceDomain.IRON -> Res.string.room_iron_story
        ShopPieceDomain.PATTERNS -> Res.string.room_patterns_story
        ShopPieceDomain.RADIO -> Res.string.room_radio_story
        ShopPieceDomain.SWAN -> Res.string.room_swan_story
        ShopPieceDomain.WARDROBE -> Res.string.room_wardrobe_story
        ShopPieceDomain.TENANT -> Res.string.room_tenant_story
    }

internal val RoomDomain.nameText: StringResource
    get() = when (this) {
        RoomDomain.SHOP -> Res.string.shop_name
        RoomDomain.WORKROOM -> Res.string.room_name
    }

// How many of its things are back.
internal val RoomDomain.backText: StringResource
    get() = when (this) {
        RoomDomain.SHOP -> Res.string.shop
        RoomDomain.WORKROOM -> Res.string.room
    }

// Names what just came back.
internal val RoomDomain.restoredText: StringResource
    get() = when (this) {
        RoomDomain.SHOP -> Res.string.shop_back
        RoomDomain.WORKROOM -> Res.string.room_back
    }

// Names what the open drawer brings.
internal val RoomDomain.nextText: StringResource
    get() = when (this) {
        RoomDomain.SHOP -> Res.string.shop_next
        RoomDomain.WORKROOM -> Res.string.room_next
    }
