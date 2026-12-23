package com.eyther.lumbridge.games.catrunner.presentation.text

import com.eyther.lumbridge.games.catrunner.domain.model.LootDomain
import com.eyther.lumbridge.games.catrunner.generated.resources.Res
import com.eyther.lumbridge.games.catrunner.generated.resources.cakes
import com.eyther.lumbridge.games.catrunner.generated.resources.cartridges
import com.eyther.lumbridge.games.catrunner.generated.resources.crystal_balls
import com.eyther.lumbridge.games.catrunner.generated.resources.geraniums
import com.eyther.lumbridge.games.catrunner.generated.resources.gnomes
import com.eyther.lumbridge.games.catrunner.generated.resources.grandads
import com.eyther.lumbridge.games.catrunner.generated.resources.loot_cake
import com.eyther.lumbridge.games.catrunner.generated.resources.loot_cartridges
import com.eyther.lumbridge.games.catrunner.generated.resources.loot_crystal_ball
import com.eyther.lumbridge.games.catrunner.generated.resources.loot_geranium
import com.eyther.lumbridge.games.catrunner.generated.resources.loot_gnome
import com.eyther.lumbridge.games.catrunner.generated.resources.loot_popcorn
import com.eyther.lumbridge.games.catrunner.generated.resources.loot_pumpkin
import com.eyther.lumbridge.games.catrunner.generated.resources.loot_robot
import com.eyther.lumbridge.games.catrunner.generated.resources.loot_trophy
import com.eyther.lumbridge.games.catrunner.generated.resources.loot_urn
import com.eyther.lumbridge.games.catrunner.generated.resources.loot_vase
import com.eyther.lumbridge.games.catrunner.generated.resources.popcorns
import com.eyther.lumbridge.games.catrunner.generated.resources.pumpkins
import com.eyther.lumbridge.games.catrunner.generated.resources.robots
import com.eyther.lumbridge.games.catrunner.generated.resources.trophies
import com.eyther.lumbridge.games.catrunner.generated.resources.vases
import org.jetbrains.compose.resources.PluralStringResource
import org.jetbrains.compose.resources.StringResource

internal val LootDomain.nameText: StringResource
    get() = when (this) {
        LootDomain.VASE -> Res.string.loot_vase
        LootDomain.GERANIUM -> Res.string.loot_geranium
        LootDomain.GNOME -> Res.string.loot_gnome
        LootDomain.TROPHY -> Res.string.loot_trophy
        LootDomain.URN -> Res.string.loot_urn
        LootDomain.CAKE -> Res.string.loot_cake
        LootDomain.PUMPKIN -> Res.string.loot_pumpkin
        LootDomain.CRYSTAL_BALL -> Res.string.loot_crystal_ball
        LootDomain.CARTRIDGES -> Res.string.loot_cartridges
        LootDomain.ROBOT -> Res.string.loot_robot
        LootDomain.POPCORN -> Res.string.loot_popcorn
    }

internal val LootDomain.countText: PluralStringResource
    get() = when (this) {
        LootDomain.VASE -> Res.plurals.vases
        LootDomain.GERANIUM -> Res.plurals.geraniums
        LootDomain.GNOME -> Res.plurals.gnomes
        LootDomain.TROPHY -> Res.plurals.trophies
        LootDomain.URN -> Res.plurals.grandads
        LootDomain.CAKE -> Res.plurals.cakes
        LootDomain.PUMPKIN -> Res.plurals.pumpkins
        LootDomain.CRYSTAL_BALL -> Res.plurals.crystal_balls
        LootDomain.CARTRIDGES -> Res.plurals.cartridges
        LootDomain.ROBOT -> Res.plurals.robots
        LootDomain.POPCORN -> Res.plurals.popcorns
    }
