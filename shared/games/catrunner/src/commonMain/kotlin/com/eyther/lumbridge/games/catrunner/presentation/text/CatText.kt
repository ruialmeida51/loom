package com.eyther.lumbridge.games.catrunner.presentation.text

import androidx.compose.runtime.Composable
import com.eyther.lumbridge.games.catrunner.domain.model.DisguiseDomain
import com.eyther.lumbridge.games.catrunner.domain.model.MissionDomain
import com.eyther.lumbridge.games.catrunner.domain.model.MissionKindDomain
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
import com.eyther.lumbridge.games.catrunner.generated.resources.mission_close
import com.eyther.lumbridge.games.catrunner.generated.resources.mission_combo
import com.eyther.lumbridge.games.catrunner.generated.resources.mission_escape
import com.eyther.lumbridge.games.catrunner.generated.resources.mission_far
import com.eyther.lumbridge.games.catrunner.generated.resources.mission_fish
import com.eyther.lumbridge.games.catrunner.generated.resources.mission_pigeons
import com.eyther.lumbridge.games.catrunner.generated.resources.mission_smash
import com.eyther.lumbridge.games.catrunner.generated.resources.note_done
import com.eyther.lumbridge.games.catrunner.generated.resources.note_first
import com.eyther.lumbridge.games.catrunner.generated.resources.power_dash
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
import com.eyther.lumbridge.games.catrunner.generated.resources.upgrade_dash
import com.eyther.lumbridge.games.catrunner.generated.resources.upgrade_head_start
import com.eyther.lumbridge.games.catrunner.generated.resources.upgrade_magnet
import com.eyther.lumbridge.games.catrunner.generated.resources.upgrade_shield
import com.eyther.lumbridge.games.catrunner.generated.resources.upgrade_springs
import com.eyther.lumbridge.games.catrunner.presentation.viewmodel.contracts.RunNotice
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun MissionDomain.text(): String = when (kind) {
    MissionKindDomain.FAR -> stringResource(Res.string.mission_far, goal)
    MissionKindDomain.SMASH -> stringResource(Res.string.mission_smash, goal)
    MissionKindDomain.FISH -> stringResource(Res.string.mission_fish, goal)
    MissionKindDomain.CLOSE -> stringResource(Res.string.mission_close, goal)
    MissionKindDomain.PIGEONS -> stringResource(Res.string.mission_pigeons, goal)
    MissionKindDomain.COMBO -> stringResource(Res.string.mission_combo, goal)
    MissionKindDomain.ESCAPE -> stringResource(Res.string.mission_escape, goal)
}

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

@Composable
internal fun RunNotice.text(): String = when (this) {
    is RunNotice.HowTo -> stringResource(Res.string.note_first)
    is RunNotice.Power -> stringResource(
        when (power) {
            PowerDomain.MAGNET -> Res.string.power_magnet
            PowerDomain.SHIELD -> Res.string.power_shield
            PowerDomain.SPRINGS -> Res.string.power_springs
            PowerDomain.DASH -> Res.string.power_dash
        },
    )
    is RunNotice.MissionDone -> stringResource(Res.string.note_done, mission.text())
}

internal val UpgradeDomain.nameText: StringResource
    get() = when (this) {
        UpgradeDomain.MAGNET -> Res.string.upgrade_magnet
        UpgradeDomain.SHIELD -> Res.string.upgrade_shield
        UpgradeDomain.SPRINGS -> Res.string.upgrade_springs
        UpgradeDomain.DASH -> Res.string.upgrade_dash
        UpgradeDomain.HEAD_START -> Res.string.upgrade_head_start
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
