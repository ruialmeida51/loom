package com.eyther.lumbridge.games.catrunner.presentation.text

import androidx.compose.runtime.Composable
import com.eyther.lumbridge.games.catrunner.domain.model.DistrictDomain
import com.eyther.lumbridge.games.catrunner.domain.model.LootDomain
import com.eyther.lumbridge.games.catrunner.domain.model.PlaceDomain
import com.eyther.lumbridge.games.catrunner.domain.model.PowerDomain
import com.eyther.lumbridge.games.catrunner.generated.resources.Res
import com.eyther.lumbridge.games.catrunner.generated.resources.bumped_1
import com.eyther.lumbridge.games.catrunner.generated.resources.bumped_2
import com.eyther.lumbridge.games.catrunner.generated.resources.bumped_3
import com.eyther.lumbridge.games.catrunner.generated.resources.carry_on
import com.eyther.lumbridge.games.catrunner.generated.resources.chase_lines
import com.eyther.lumbridge.games.catrunner.generated.resources.chased
import com.eyther.lumbridge.games.catrunner.generated.resources.clean_escape
import com.eyther.lumbridge.games.catrunner.generated.resources.close_shave
import com.eyther.lumbridge.games.catrunner.generated.resources.district_arcade
import com.eyther.lumbridge.games.catrunner.generated.resources.district_film
import com.eyther.lumbridge.games.catrunner.generated.resources.district_gardens
import com.eyther.lumbridge.games.catrunner.generated.resources.district_harbour
import com.eyther.lumbridge.games.catrunner.generated.resources.district_haunted
import com.eyther.lumbridge.games.catrunner.generated.resources.district_market
import com.eyther.lumbridge.games.catrunner.generated.resources.district_old_town
import com.eyther.lumbridge.games.catrunner.generated.resources.district_snow
import com.eyther.lumbridge.games.catrunner.generated.resources.district_space
import com.eyther.lumbridge.games.catrunner.generated.resources.escape_lines
import com.eyther.lumbridge.games.catrunner.generated.resources.escape_pays
import com.eyther.lumbridge.games.catrunner.generated.resources.fell_1
import com.eyther.lumbridge.games.catrunner.generated.resources.fell_2
import com.eyther.lumbridge.games.catrunner.generated.resources.hint_gardens
import com.eyther.lumbridge.games.catrunner.generated.resources.hint_harbour
import com.eyther.lumbridge.games.catrunner.generated.resources.hint_market
import com.eyther.lumbridge.games.catrunner.generated.resources.hint_rooftops
import com.eyther.lumbridge.games.catrunner.generated.resources.hint_snow
import com.eyther.lumbridge.games.catrunner.generated.resources.in_a_row
import com.eyther.lumbridge.games.catrunner.generated.resources.jump_the_crates
import com.eyther.lumbridge.games.catrunner.generated.resources.pigeon
import com.eyther.lumbridge.games.catrunner.generated.resources.shield_burst
import com.eyther.lumbridge.games.catrunner.generated.resources.shout_dash
import com.eyther.lumbridge.games.catrunner.generated.resources.shout_magnet
import com.eyther.lumbridge.games.catrunner.generated.resources.shout_shield
import com.eyther.lumbridge.games.catrunner.generated.resources.shout_springs
import com.eyther.lumbridge.games.catrunner.generated.resources.signs_arcade
import com.eyther.lumbridge.games.catrunner.generated.resources.signs_film
import com.eyther.lumbridge.games.catrunner.generated.resources.signs_gardens
import com.eyther.lumbridge.games.catrunner.generated.resources.signs_harbour
import com.eyther.lumbridge.games.catrunner.generated.resources.signs_haunted
import com.eyther.lumbridge.games.catrunner.generated.resources.signs_market
import com.eyther.lumbridge.games.catrunner.generated.resources.signs_old_town
import com.eyther.lumbridge.games.catrunner.generated.resources.signs_snow
import com.eyther.lumbridge.games.catrunner.generated.resources.signs_space
import com.eyther.lumbridge.games.catrunner.generated.resources.your_best
import com.eyther.lumbridge.games.catrunner.presentation.board.RunShouts
import org.jetbrains.compose.resources.StringArrayResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource

/** Everything the board can write, in the player's language. */
@Composable
internal fun runShouts() = RunShouts(
    districts = DistrictDomain.entries.associateWith { stringResource(it.nameText) },
    hints = PlaceDomain.entries.associateWith { place -> stringResource(place.hintText) },
    signs = DistrictDomain.entries.associateWith { stringArrayResource(it.signsText) },
    loot = LootDomain.entries.associateWith { loot -> stringResource(loot.nameText) },
    powers = PowerDomain.entries.associateWith { power -> stringResource(power.shoutText) },
    fell = listOf(stringResource(Res.string.fell_1), stringResource(Res.string.fell_2)),
    bumped = listOf(
        stringResource(Res.string.bumped_1),
        stringResource(Res.string.bumped_2),
        stringResource(Res.string.bumped_3),
    ),
    pigeon = stringResource(Res.string.pigeon),
    closeShave = stringResource(Res.string.close_shave),
    shield = stringResource(Res.string.shield_burst),
    chased = stringResource(Res.string.chased),
    jumpTheCrates = stringResource(Res.string.jump_the_crates),
    escapePays = stringResource(Res.string.escape_pays, RunShouts.COUNT),
    cleanEscape = stringResource(Res.string.clean_escape),
    chases = stringArrayResource(Res.array.chase_lines),
    escapes = stringArrayResource(Res.array.escape_lines),
    inARow = stringResource(Res.string.in_a_row, RunShouts.COUNT),
    best = stringResource(Res.string.your_best),
    carryOn = stringResource(Res.string.carry_on),
)

private val PlaceDomain.hintText: StringResource
    get() = when (this) {
        PlaceDomain.ROOFTOPS -> Res.string.hint_rooftops
        PlaceDomain.GARDENS -> Res.string.hint_gardens
        PlaceDomain.MARKET -> Res.string.hint_market
        PlaceDomain.HARBOUR -> Res.string.hint_harbour
        PlaceDomain.SNOW -> Res.string.hint_snow
    }

private val PowerDomain.shoutText: StringResource
    get() = when (this) {
        PowerDomain.MAGNET -> Res.string.shout_magnet
        PowerDomain.SHIELD -> Res.string.shout_shield
        PowerDomain.SPRINGS -> Res.string.shout_springs
        PowerDomain.DASH -> Res.string.shout_dash
    }

private val DistrictDomain.nameText: StringResource
    get() = when (this) {
        DistrictDomain.OLD_TOWN -> Res.string.district_old_town
        DistrictDomain.GARDENS -> Res.string.district_gardens
        DistrictDomain.MARKET -> Res.string.district_market
        DistrictDomain.HARBOUR -> Res.string.district_harbour
        DistrictDomain.SNOW -> Res.string.district_snow
        DistrictDomain.HAUNTED -> Res.string.district_haunted
        DistrictDomain.ARCADE -> Res.string.district_arcade
        DistrictDomain.SPACE -> Res.string.district_space
        DistrictDomain.FILM -> Res.string.district_film
    }

private val DistrictDomain.signsText: StringArrayResource
    get() = when (this) {
        DistrictDomain.OLD_TOWN -> Res.array.signs_old_town
        DistrictDomain.GARDENS -> Res.array.signs_gardens
        DistrictDomain.MARKET -> Res.array.signs_market
        DistrictDomain.HARBOUR -> Res.array.signs_harbour
        DistrictDomain.SNOW -> Res.array.signs_snow
        DistrictDomain.HAUNTED -> Res.array.signs_haunted
        DistrictDomain.ARCADE -> Res.array.signs_arcade
        DistrictDomain.SPACE -> Res.array.signs_space
        DistrictDomain.FILM -> Res.array.signs_film
    }
