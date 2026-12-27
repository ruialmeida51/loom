package com.eyther.lumbridge.games.duststorm.presentation.text

import com.eyther.lumbridge.games.duststorm.domain.StormTuning
import com.eyther.lumbridge.games.duststorm.domain.model.StormWeaponDomain
import com.eyther.lumbridge.games.duststorm.generated.resources.Res
import com.eyther.lumbridge.games.duststorm.generated.resources.alarm
import com.eyther.lumbridge.games.duststorm.generated.resources.alarm_1
import com.eyther.lumbridge.games.duststorm.generated.resources.alarm_2
import com.eyther.lumbridge.games.duststorm.generated.resources.alarm_3
import com.eyther.lumbridge.games.duststorm.generated.resources.alarm_4
import com.eyther.lumbridge.games.duststorm.generated.resources.alarm_5
import com.eyther.lumbridge.games.duststorm.generated.resources.alarm_evolved
import com.eyther.lumbridge.games.duststorm.generated.resources.alarm_evolved_story
import com.eyther.lumbridge.games.duststorm.generated.resources.broom
import com.eyther.lumbridge.games.duststorm.generated.resources.broom_1
import com.eyther.lumbridge.games.duststorm.generated.resources.broom_2
import com.eyther.lumbridge.games.duststorm.generated.resources.broom_3
import com.eyther.lumbridge.games.duststorm.generated.resources.broom_4
import com.eyther.lumbridge.games.duststorm.generated.resources.broom_5
import com.eyther.lumbridge.games.duststorm.generated.resources.broom_evolved
import com.eyther.lumbridge.games.duststorm.generated.resources.broom_evolved_story
import com.eyther.lumbridge.games.duststorm.generated.resources.cushion
import com.eyther.lumbridge.games.duststorm.generated.resources.cushion_1
import com.eyther.lumbridge.games.duststorm.generated.resources.cushion_2
import com.eyther.lumbridge.games.duststorm.generated.resources.cushion_3
import com.eyther.lumbridge.games.duststorm.generated.resources.cushion_4
import com.eyther.lumbridge.games.duststorm.generated.resources.cushion_5
import com.eyther.lumbridge.games.duststorm.generated.resources.cushion_evolved
import com.eyther.lumbridge.games.duststorm.generated.resources.cushion_evolved_story
import com.eyther.lumbridge.games.duststorm.generated.resources.ducks
import com.eyther.lumbridge.games.duststorm.generated.resources.ducks_1
import com.eyther.lumbridge.games.duststorm.generated.resources.ducks_2
import com.eyther.lumbridge.games.duststorm.generated.resources.ducks_3
import com.eyther.lumbridge.games.duststorm.generated.resources.ducks_4
import com.eyther.lumbridge.games.duststorm.generated.resources.ducks_5
import com.eyther.lumbridge.games.duststorm.generated.resources.ducks_evolved
import com.eyther.lumbridge.games.duststorm.generated.resources.ducks_evolved_story
import com.eyther.lumbridge.games.duststorm.generated.resources.forks
import com.eyther.lumbridge.games.duststorm.generated.resources.forks_1
import com.eyther.lumbridge.games.duststorm.generated.resources.forks_2
import com.eyther.lumbridge.games.duststorm.generated.resources.forks_3
import com.eyther.lumbridge.games.duststorm.generated.resources.forks_4
import com.eyther.lumbridge.games.duststorm.generated.resources.forks_5
import com.eyther.lumbridge.games.duststorm.generated.resources.forks_evolved
import com.eyther.lumbridge.games.duststorm.generated.resources.forks_evolved_story
import com.eyther.lumbridge.games.duststorm.generated.resources.hanger
import com.eyther.lumbridge.games.duststorm.generated.resources.hanger_1
import com.eyther.lumbridge.games.duststorm.generated.resources.hanger_2
import com.eyther.lumbridge.games.duststorm.generated.resources.hanger_3
import com.eyther.lumbridge.games.duststorm.generated.resources.hanger_4
import com.eyther.lumbridge.games.duststorm.generated.resources.hanger_5
import com.eyther.lumbridge.games.duststorm.generated.resources.hanger_evolved
import com.eyther.lumbridge.games.duststorm.generated.resources.hanger_evolved_story
import com.eyther.lumbridge.games.duststorm.generated.resources.light
import com.eyther.lumbridge.games.duststorm.generated.resources.light_1
import com.eyther.lumbridge.games.duststorm.generated.resources.light_2
import com.eyther.lumbridge.games.duststorm.generated.resources.light_3
import com.eyther.lumbridge.games.duststorm.generated.resources.light_4
import com.eyther.lumbridge.games.duststorm.generated.resources.light_5
import com.eyther.lumbridge.games.duststorm.generated.resources.light_evolved
import com.eyther.lumbridge.games.duststorm.generated.resources.light_evolved_story
import com.eyther.lumbridge.games.duststorm.generated.resources.marbles
import com.eyther.lumbridge.games.duststorm.generated.resources.marbles_1
import com.eyther.lumbridge.games.duststorm.generated.resources.marbles_2
import com.eyther.lumbridge.games.duststorm.generated.resources.marbles_3
import com.eyther.lumbridge.games.duststorm.generated.resources.marbles_4
import com.eyther.lumbridge.games.duststorm.generated.resources.marbles_5
import com.eyther.lumbridge.games.duststorm.generated.resources.marbles_evolved
import com.eyther.lumbridge.games.duststorm.generated.resources.marbles_evolved_story
import com.eyther.lumbridge.games.duststorm.generated.resources.puddle
import com.eyther.lumbridge.games.duststorm.generated.resources.puddle_1
import com.eyther.lumbridge.games.duststorm.generated.resources.puddle_2
import com.eyther.lumbridge.games.duststorm.generated.resources.puddle_3
import com.eyther.lumbridge.games.duststorm.generated.resources.puddle_4
import com.eyther.lumbridge.games.duststorm.generated.resources.puddle_5
import com.eyther.lumbridge.games.duststorm.generated.resources.puddle_evolved
import com.eyther.lumbridge.games.duststorm.generated.resources.puddle_evolved_story
import com.eyther.lumbridge.games.duststorm.generated.resources.robot
import com.eyther.lumbridge.games.duststorm.generated.resources.robot_1
import com.eyther.lumbridge.games.duststorm.generated.resources.robot_2
import com.eyther.lumbridge.games.duststorm.generated.resources.robot_3
import com.eyther.lumbridge.games.duststorm.generated.resources.robot_4
import com.eyther.lumbridge.games.duststorm.generated.resources.robot_5
import com.eyther.lumbridge.games.duststorm.generated.resources.robot_evolved
import com.eyther.lumbridge.games.duststorm.generated.resources.robot_evolved_story
import com.eyther.lumbridge.games.duststorm.generated.resources.spines
import com.eyther.lumbridge.games.duststorm.generated.resources.spines_1
import com.eyther.lumbridge.games.duststorm.generated.resources.spines_2
import com.eyther.lumbridge.games.duststorm.generated.resources.spines_3
import com.eyther.lumbridge.games.duststorm.generated.resources.spines_4
import com.eyther.lumbridge.games.duststorm.generated.resources.spines_5
import com.eyther.lumbridge.games.duststorm.generated.resources.spines_evolved
import com.eyther.lumbridge.games.duststorm.generated.resources.spines_evolved_story
import com.eyther.lumbridge.games.duststorm.generated.resources.steam
import com.eyther.lumbridge.games.duststorm.generated.resources.steam_1
import com.eyther.lumbridge.games.duststorm.generated.resources.steam_2
import com.eyther.lumbridge.games.duststorm.generated.resources.steam_3
import com.eyther.lumbridge.games.duststorm.generated.resources.steam_4
import com.eyther.lumbridge.games.duststorm.generated.resources.steam_5
import com.eyther.lumbridge.games.duststorm.generated.resources.steam_evolved
import com.eyther.lumbridge.games.duststorm.generated.resources.steam_evolved_story
import com.eyther.lumbridge.games.duststorm.generated.resources.toast
import com.eyther.lumbridge.games.duststorm.generated.resources.toast_1
import com.eyther.lumbridge.games.duststorm.generated.resources.toast_2
import com.eyther.lumbridge.games.duststorm.generated.resources.toast_3
import com.eyther.lumbridge.games.duststorm.generated.resources.toast_4
import com.eyther.lumbridge.games.duststorm.generated.resources.toast_5
import com.eyther.lumbridge.games.duststorm.generated.resources.toast_evolved
import com.eyther.lumbridge.games.duststorm.generated.resources.toast_evolved_story
import com.eyther.lumbridge.games.duststorm.generated.resources.torch
import com.eyther.lumbridge.games.duststorm.generated.resources.torch_1
import com.eyther.lumbridge.games.duststorm.generated.resources.torch_2
import com.eyther.lumbridge.games.duststorm.generated.resources.torch_3
import com.eyther.lumbridge.games.duststorm.generated.resources.torch_4
import com.eyther.lumbridge.games.duststorm.generated.resources.torch_5
import com.eyther.lumbridge.games.duststorm.generated.resources.torch_evolved
import com.eyther.lumbridge.games.duststorm.generated.resources.torch_evolved_story
import org.jetbrains.compose.resources.StringResource

internal val StormWeaponDomain.nameText: StringResource
    get() = when (this) {
        StormWeaponDomain.SPINES -> Res.string.spines
        StormWeaponDomain.STEAM -> Res.string.steam
        StormWeaponDomain.LIGHT -> Res.string.light
        StormWeaponDomain.BROOM -> Res.string.broom
        StormWeaponDomain.DUCKS -> Res.string.ducks
        StormWeaponDomain.MARBLES -> Res.string.marbles
        StormWeaponDomain.TOAST -> Res.string.toast
        StormWeaponDomain.FORKS -> Res.string.forks
        StormWeaponDomain.HANGER -> Res.string.hanger
        StormWeaponDomain.PUDDLE -> Res.string.puddle
        StormWeaponDomain.ROBOT -> Res.string.robot
        StormWeaponDomain.CUSHION -> Res.string.cushion
        StormWeaponDomain.ALARM -> Res.string.alarm
        StormWeaponDomain.TORCH -> Res.string.torch
    }

/** What the weapon does from [level] on. */
internal fun StormWeaponDomain.levelText(level: Int): StringResource = when (this) {
    StormWeaponDomain.SPINES -> SpinesLevels
    StormWeaponDomain.STEAM -> SteamLevels
    StormWeaponDomain.LIGHT -> LightLevels
    StormWeaponDomain.BROOM -> BroomLevels
    StormWeaponDomain.DUCKS -> DucksLevels
    StormWeaponDomain.MARBLES -> MarblesLevels
    StormWeaponDomain.TOAST -> ToastLevels
    StormWeaponDomain.FORKS -> ForksLevels
    StormWeaponDomain.HANGER -> HangerLevels
    StormWeaponDomain.PUDDLE -> PuddleLevels
    StormWeaponDomain.ROBOT -> RobotLevels
    StormWeaponDomain.CUSHION -> CushionLevels
    StormWeaponDomain.ALARM -> AlarmLevels
    StormWeaponDomain.TORCH -> TorchLevels
}[level.coerceIn(1, StormTuning.LAST_LEVEL) - 1]

internal val StormWeaponDomain.evolvedText: StringResource
    get() = when (this) {
        StormWeaponDomain.SPINES -> Res.string.spines_evolved
        StormWeaponDomain.STEAM -> Res.string.steam_evolved
        StormWeaponDomain.LIGHT -> Res.string.light_evolved
        StormWeaponDomain.BROOM -> Res.string.broom_evolved
        StormWeaponDomain.DUCKS -> Res.string.ducks_evolved
        StormWeaponDomain.MARBLES -> Res.string.marbles_evolved
        StormWeaponDomain.TOAST -> Res.string.toast_evolved
        StormWeaponDomain.FORKS -> Res.string.forks_evolved
        StormWeaponDomain.HANGER -> Res.string.hanger_evolved
        StormWeaponDomain.PUDDLE -> Res.string.puddle_evolved
        StormWeaponDomain.ROBOT -> Res.string.robot_evolved
        StormWeaponDomain.CUSHION -> Res.string.cushion_evolved
        StormWeaponDomain.ALARM -> Res.string.alarm_evolved
        StormWeaponDomain.TORCH -> Res.string.torch_evolved
    }

internal val StormWeaponDomain.evolvedStory: StringResource
    get() = when (this) {
        StormWeaponDomain.SPINES -> Res.string.spines_evolved_story
        StormWeaponDomain.STEAM -> Res.string.steam_evolved_story
        StormWeaponDomain.LIGHT -> Res.string.light_evolved_story
        StormWeaponDomain.BROOM -> Res.string.broom_evolved_story
        StormWeaponDomain.DUCKS -> Res.string.ducks_evolved_story
        StormWeaponDomain.MARBLES -> Res.string.marbles_evolved_story
        StormWeaponDomain.TOAST -> Res.string.toast_evolved_story
        StormWeaponDomain.FORKS -> Res.string.forks_evolved_story
        StormWeaponDomain.HANGER -> Res.string.hanger_evolved_story
        StormWeaponDomain.PUDDLE -> Res.string.puddle_evolved_story
        StormWeaponDomain.ROBOT -> Res.string.robot_evolved_story
        StormWeaponDomain.CUSHION -> Res.string.cushion_evolved_story
        StormWeaponDomain.ALARM -> Res.string.alarm_evolved_story
        StormWeaponDomain.TORCH -> Res.string.torch_evolved_story
    }

private val SpinesLevels = listOf(
    Res.string.spines_1,
    Res.string.spines_2,
    Res.string.spines_3,
    Res.string.spines_4,
    Res.string.spines_5,
)

private val SteamLevels = listOf(
    Res.string.steam_1,
    Res.string.steam_2,
    Res.string.steam_3,
    Res.string.steam_4,
    Res.string.steam_5,
)

private val LightLevels = listOf(
    Res.string.light_1,
    Res.string.light_2,
    Res.string.light_3,
    Res.string.light_4,
    Res.string.light_5,
)

private val BroomLevels = listOf(
    Res.string.broom_1,
    Res.string.broom_2,
    Res.string.broom_3,
    Res.string.broom_4,
    Res.string.broom_5,
)

private val DucksLevels = listOf(
    Res.string.ducks_1,
    Res.string.ducks_2,
    Res.string.ducks_3,
    Res.string.ducks_4,
    Res.string.ducks_5,
)

private val MarblesLevels = listOf(
    Res.string.marbles_1,
    Res.string.marbles_2,
    Res.string.marbles_3,
    Res.string.marbles_4,
    Res.string.marbles_5,
)

private val ToastLevels = listOf(
    Res.string.toast_1,
    Res.string.toast_2,
    Res.string.toast_3,
    Res.string.toast_4,
    Res.string.toast_5,
)

private val ForksLevels = listOf(
    Res.string.forks_1,
    Res.string.forks_2,
    Res.string.forks_3,
    Res.string.forks_4,
    Res.string.forks_5,
)

private val HangerLevels = listOf(
    Res.string.hanger_1,
    Res.string.hanger_2,
    Res.string.hanger_3,
    Res.string.hanger_4,
    Res.string.hanger_5,
)

private val PuddleLevels = listOf(
    Res.string.puddle_1,
    Res.string.puddle_2,
    Res.string.puddle_3,
    Res.string.puddle_4,
    Res.string.puddle_5,
)

private val RobotLevels = listOf(
    Res.string.robot_1,
    Res.string.robot_2,
    Res.string.robot_3,
    Res.string.robot_4,
    Res.string.robot_5,
)

private val CushionLevels = listOf(
    Res.string.cushion_1,
    Res.string.cushion_2,
    Res.string.cushion_3,
    Res.string.cushion_4,
    Res.string.cushion_5,
)

private val AlarmLevels = listOf(
    Res.string.alarm_1,
    Res.string.alarm_2,
    Res.string.alarm_3,
    Res.string.alarm_4,
    Res.string.alarm_5,
)

private val TorchLevels = listOf(
    Res.string.torch_1,
    Res.string.torch_2,
    Res.string.torch_3,
    Res.string.torch_4,
    Res.string.torch_5,
)
