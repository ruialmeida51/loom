package com.eyther.lumbridge.games.catrunner.presentation.text

import com.eyther.lumbridge.games.catrunner.domain.model.DisguiseDomain
import com.eyther.lumbridge.games.catrunner.domain.model.LootDomain
import com.eyther.lumbridge.games.catrunner.domain.model.PowerDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RunnerDomain
import com.eyther.lumbridge.games.catrunner.domain.model.UpgradeDomain
import com.eyther.lumbridge.games.catrunner.generated.resources.Res
import com.eyther.lumbridge.games.catrunner.generated.resources.disguise_bow
import com.eyther.lumbridge.games.catrunner.generated.resources.disguise_bow_text
import com.eyther.lumbridge.games.catrunner.generated.resources.disguise_cosy
import com.eyther.lumbridge.games.catrunner.generated.resources.disguise_cosy_text
import com.eyther.lumbridge.games.catrunner.generated.resources.disguise_crown
import com.eyther.lumbridge.games.catrunner.generated.resources.disguise_crown_text
import com.eyther.lumbridge.games.catrunner.generated.resources.disguise_detective
import com.eyther.lumbridge.games.catrunner.generated.resources.disguise_detective_text
import com.eyther.lumbridge.games.catrunner.generated.resources.disguise_glasses
import com.eyther.lumbridge.games.catrunner.generated.resources.disguise_glasses_text
import com.eyther.lumbridge.games.catrunner.generated.resources.disguise_nightcap
import com.eyther.lumbridge.games.catrunner.generated.resources.disguise_nightcap_text
import com.eyther.lumbridge.games.catrunner.generated.resources.disguise_space
import com.eyther.lumbridge.games.catrunner.generated.resources.disguise_space_text
import com.eyther.lumbridge.games.catrunner.generated.resources.disguise_thimble
import com.eyther.lumbridge.games.catrunner.generated.resources.disguise_thimble_text
import com.eyther.lumbridge.games.catrunner.generated.resources.disguise_witch
import com.eyther.lumbridge.games.catrunner.generated.resources.disguise_witch_text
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
import com.eyther.lumbridge.games.catrunner.generated.resources.power_magnet
import com.eyther.lumbridge.games.catrunner.generated.resources.power_shield
import com.eyther.lumbridge.games.catrunner.generated.resources.power_springs
import com.eyther.lumbridge.games.catrunner.generated.resources.runner_baron
import com.eyther.lumbridge.games.catrunner.generated.resources.runner_baron_text
import com.eyther.lumbridge.games.catrunner.generated.resources.runner_black_cat
import com.eyther.lumbridge.games.catrunner.generated.resources.runner_black_cat_text
import com.eyther.lumbridge.games.catrunner.generated.resources.runner_grandad
import com.eyther.lumbridge.games.catrunner.generated.resources.runner_grandad_text
import com.eyther.lumbridge.games.catrunner.generated.resources.runner_granny
import com.eyther.lumbridge.games.catrunner.generated.resources.runner_granny_text
import com.eyther.lumbridge.games.catrunner.generated.resources.runner_marmalade
import com.eyther.lumbridge.games.catrunner.generated.resources.runner_marmalade_text
import com.eyther.lumbridge.games.catrunner.generated.resources.runner_sausage
import com.eyther.lumbridge.games.catrunner.generated.resources.runner_sausage_text
import com.eyther.lumbridge.games.catrunner.generated.resources.upgrade_bubble
import com.eyther.lumbridge.games.catrunner.generated.resources.upgrade_head_start
import com.eyther.lumbridge.games.catrunner.generated.resources.upgrade_magnet
import com.eyther.lumbridge.games.catrunner.generated.resources.upgrade_pockets
import com.eyther.lumbridge.games.catrunner.generated.resources.upgrade_springs
import org.jetbrains.compose.resources.StringResource

internal val DisguiseDomain.nameText: StringResource
    get() = when (this) {
        DisguiseDomain.BOW -> Res.string.disguise_bow
        DisguiseDomain.THIMBLE -> Res.string.disguise_thimble
        DisguiseDomain.WITCH -> Res.string.disguise_witch
        DisguiseDomain.COSY -> Res.string.disguise_cosy
        DisguiseDomain.PIXEL_GLASSES -> Res.string.disguise_glasses
        DisguiseDomain.NIGHTCAP -> Res.string.disguise_nightcap
        DisguiseDomain.DETECTIVE -> Res.string.disguise_detective
        DisguiseDomain.SPACE_HELMET -> Res.string.disguise_space
        DisguiseDomain.CROWN -> Res.string.disguise_crown
    }

internal val DisguiseDomain.descriptionText: StringResource
    get() = when (this) {
        DisguiseDomain.BOW -> Res.string.disguise_bow_text
        DisguiseDomain.THIMBLE -> Res.string.disguise_thimble_text
        DisguiseDomain.WITCH -> Res.string.disguise_witch_text
        DisguiseDomain.COSY -> Res.string.disguise_cosy_text
        DisguiseDomain.PIXEL_GLASSES -> Res.string.disguise_glasses_text
        DisguiseDomain.NIGHTCAP -> Res.string.disguise_nightcap_text
        DisguiseDomain.DETECTIVE -> Res.string.disguise_detective_text
        DisguiseDomain.SPACE_HELMET -> Res.string.disguise_space_text
        DisguiseDomain.CROWN -> Res.string.disguise_crown_text
    }

// What a power does, said when the cat finds one.
internal val PowerDomain.effectText: StringResource
    get() = when (this) {
        PowerDomain.MAGNET -> Res.string.power_magnet
        PowerDomain.SHIELD -> Res.string.power_shield
        PowerDomain.SPRINGS -> Res.string.power_springs
    }

internal val UpgradeDomain.nameText: StringResource
    get() = when (this) {
        UpgradeDomain.MAGNET -> Res.string.upgrade_magnet
        UpgradeDomain.SPRINGS -> Res.string.upgrade_springs
        UpgradeDomain.HEAD_START -> Res.string.upgrade_head_start
        UpgradeDomain.POCKETS -> Res.string.upgrade_pockets
        UpgradeDomain.BUBBLE -> Res.string.upgrade_bubble
    }

internal val RunnerDomain.nameText: StringResource
    get() = when (this) {
        RunnerDomain.BLACK_CAT -> Res.string.runner_black_cat
        RunnerDomain.MARMALADE -> Res.string.runner_marmalade
        RunnerDomain.GRANNY -> Res.string.runner_granny
        RunnerDomain.SAUSAGE -> Res.string.runner_sausage
        RunnerDomain.BARON -> Res.string.runner_baron
        RunnerDomain.GRANDAD -> Res.string.runner_grandad
    }

internal val RunnerDomain.descriptionText: StringResource
    get() = when (this) {
        RunnerDomain.BLACK_CAT -> Res.string.runner_black_cat_text
        RunnerDomain.MARMALADE -> Res.string.runner_marmalade_text
        RunnerDomain.GRANNY -> Res.string.runner_granny_text
        RunnerDomain.SAUSAGE -> Res.string.runner_sausage_text
        RunnerDomain.BARON -> Res.string.runner_baron_text
        RunnerDomain.GRANDAD -> Res.string.runner_grandad_text
    }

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
