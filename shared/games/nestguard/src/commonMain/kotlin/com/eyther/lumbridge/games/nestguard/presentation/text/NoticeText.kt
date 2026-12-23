package com.eyther.lumbridge.games.nestguard.presentation.text

import androidx.compose.runtime.Composable
import com.eyther.lumbridge.games.common.presentation.text.gameNumber
import com.eyther.lumbridge.games.nestguard.domain.model.NestNewsDomain
import com.eyther.lumbridge.games.nestguard.generated.resources.Res
import com.eyther.lumbridge.games.nestguard.generated.resources.notice_buttons
import com.eyther.lumbridge.games.nestguard.generated.resources.notice_collected
import com.eyther.lumbridge.games.nestguard.generated.resources.notice_floor_lost
import com.eyther.lumbridge.games.nestguard.generated.resources.notice_found
import com.eyther.lumbridge.games.nestguard.generated.resources.notice_joined
import com.eyther.lumbridge.games.nestguard.generated.resources.notice_landing
import com.eyther.lumbridge.games.nestguard.generated.resources.notice_move
import com.eyther.lumbridge.games.nestguard.generated.resources.notice_spot
import com.eyther.lumbridge.games.nestguard.generated.resources.notice_wave_lost
import com.eyther.lumbridge.games.nestguard.presentation.viewmodel.contracts.NestNotice
import kotlin.math.ceil
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun NestNotice.text(): String = when (this) {
    is NestNotice.News -> news.text()
    is NestNotice.NotEnoughButtons -> stringResource(
        Res.string.notice_buttons,
        gameNumber(ceil(missing)),
        stringResource(hero.nameText),
    )
    is NestNotice.MoveCharging -> stringResource(
        Res.string.notice_move,
        stringResource(hero.moveText),
        stringResource(hero.moveJobText),
    )
    is NestNotice.StandBesideThePath -> stringResource(Res.string.notice_spot)
    is NestNotice.CollectedAlone ->
        stringResource(Res.string.notice_collected, gameNumber(buttons))
}

@Composable
private fun NestNewsDomain.text(): String = when (this) {
    is NestNewsDomain.HeroJoined -> stringResource(
        Res.string.notice_joined,
        stringResource(hero.nameText),
        stringResource(hero.jobText),
    )
    is NestNewsDomain.GearFound ->
        stringResource(Res.string.notice_found, stringResource(gear.nameText))
    is NestNewsDomain.LandingReached -> stringResource(
        Res.string.notice_landing,
        floor,
        stringResource(landing.nameText),
        stringResource(landing.isText),
    )
    is NestNewsDomain.WaveLost -> stringResource(Res.string.notice_wave_lost, wave)
    is NestNewsDomain.FloorLost -> stringResource(Res.string.notice_floor_lost, floor)
}
