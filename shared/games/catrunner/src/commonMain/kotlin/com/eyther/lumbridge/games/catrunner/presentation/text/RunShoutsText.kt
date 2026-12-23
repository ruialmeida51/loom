package com.eyther.lumbridge.games.catrunner.presentation.text

import androidx.compose.runtime.Composable
import com.eyther.lumbridge.games.catrunner.domain.model.DistrictDomain
import com.eyther.lumbridge.games.catrunner.domain.model.LootDomain
import com.eyther.lumbridge.games.catrunner.generated.resources.Res
import com.eyther.lumbridge.games.catrunner.generated.resources.bumped_1
import com.eyther.lumbridge.games.catrunner.generated.resources.bumped_2
import com.eyther.lumbridge.games.catrunner.generated.resources.bumped_3
import com.eyther.lumbridge.games.catrunner.generated.resources.carry_on
import com.eyther.lumbridge.games.catrunner.generated.resources.close_shave
import com.eyther.lumbridge.games.catrunner.generated.resources.district_arcade
import com.eyther.lumbridge.games.catrunner.generated.resources.district_film
import com.eyther.lumbridge.games.catrunner.generated.resources.district_haunted
import com.eyther.lumbridge.games.catrunner.generated.resources.district_old_town
import com.eyther.lumbridge.games.catrunner.generated.resources.district_space
import com.eyther.lumbridge.games.catrunner.generated.resources.fell_1
import com.eyther.lumbridge.games.catrunner.generated.resources.fell_2
import com.eyther.lumbridge.games.catrunner.generated.resources.hour_dawn
import com.eyther.lumbridge.games.catrunner.generated.resources.hour_dusk
import com.eyther.lumbridge.games.catrunner.generated.resources.hour_fog
import com.eyther.lumbridge.games.catrunner.generated.resources.hour_golden
import com.eyther.lumbridge.games.catrunner.generated.resources.hour_midnight
import com.eyther.lumbridge.games.catrunner.generated.resources.hour_noon
import com.eyther.lumbridge.games.catrunner.generated.resources.hour_rain
import com.eyther.lumbridge.games.catrunner.generated.resources.in_a_row
import com.eyther.lumbridge.games.catrunner.generated.resources.pigeon
import com.eyther.lumbridge.games.catrunner.generated.resources.signs_arcade
import com.eyther.lumbridge.games.catrunner.generated.resources.signs_film
import com.eyther.lumbridge.games.catrunner.generated.resources.signs_haunted
import com.eyther.lumbridge.games.catrunner.generated.resources.signs_old_town
import com.eyther.lumbridge.games.catrunner.generated.resources.signs_space
import com.eyther.lumbridge.games.catrunner.generated.resources.umbrella
import com.eyther.lumbridge.games.catrunner.generated.resources.your_best
import com.eyther.lumbridge.games.catrunner.presentation.board.RunShouts
import com.eyther.lumbridge.games.catrunner.presentation.theme.Hour
import org.jetbrains.compose.resources.StringArrayResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource

/** Everything the board can write, in the player's language. */
@Composable
internal fun runShouts() = RunShouts(
    hours = Hour.entries.associateWith { hour -> stringResource(hour.nameText) },
    districts = DistrictDomain.entries.associateWith { stringResource(it.nameText) },
    signs = DistrictDomain.entries.associateWith { stringArrayResource(it.signsText) },
    loot = LootDomain.entries.associateWith { loot -> stringResource(loot.nameText) },
    fell = listOf(stringResource(Res.string.fell_1), stringResource(Res.string.fell_2)),
    bumped = listOf(
        stringResource(Res.string.bumped_1),
        stringResource(Res.string.bumped_2),
        stringResource(Res.string.bumped_3),
    ),
    pigeon = stringResource(Res.string.pigeon),
    closeShave = stringResource(Res.string.close_shave),
    umbrella = stringResource(Res.string.umbrella),
    inARow = stringResource(Res.string.in_a_row, RunShouts.COUNT),
    best = stringResource(Res.string.your_best),
    carryOn = stringResource(Res.string.carry_on),
)

private val Hour.nameText: StringResource
    get() = when (this) {
        Hour.MIDNIGHT -> Res.string.hour_midnight
        Hour.RAIN -> Res.string.hour_rain
        Hour.FOG -> Res.string.hour_fog
        Hour.DAWN -> Res.string.hour_dawn
        Hour.NOON -> Res.string.hour_noon
        Hour.GOLDEN -> Res.string.hour_golden
        Hour.DUSK -> Res.string.hour_dusk
    }

private val DistrictDomain.nameText: StringResource
    get() = when (this) {
        DistrictDomain.OLD_TOWN -> Res.string.district_old_town
        DistrictDomain.HAUNTED -> Res.string.district_haunted
        DistrictDomain.ARCADE -> Res.string.district_arcade
        DistrictDomain.SPACE -> Res.string.district_space
        DistrictDomain.FILM -> Res.string.district_film
    }

private val DistrictDomain.signsText: StringArrayResource
    get() = when (this) {
        DistrictDomain.OLD_TOWN -> Res.array.signs_old_town
        DistrictDomain.HAUNTED -> Res.array.signs_haunted
        DistrictDomain.ARCADE -> Res.array.signs_arcade
        DistrictDomain.SPACE -> Res.array.signs_space
        DistrictDomain.FILM -> Res.array.signs_film
    }
