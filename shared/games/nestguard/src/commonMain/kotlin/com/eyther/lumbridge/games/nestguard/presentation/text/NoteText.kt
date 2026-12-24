package com.eyther.lumbridge.games.nestguard.presentation.text

import androidx.compose.runtime.Composable
import com.eyther.lumbridge.games.nestguard.generated.resources.Res
import com.eyther.lumbridge.games.nestguard.generated.resources.hint_build
import com.eyther.lumbridge.games.nestguard.generated.resources.hint_joined
import com.eyther.lumbridge.games.nestguard.generated.resources.hint_start
import com.eyther.lumbridge.games.nestguard.generated.resources.hint_way
import com.eyther.lumbridge.games.nestguard.generated.resources.paused
import com.eyther.lumbridge.games.nestguard.generated.resources.power_aim
import com.eyther.lumbridge.games.nestguard.presentation.viewmodel.contracts.NestNote
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun NestNote.text(): String = when (this) {
    is NestNote.Build -> stringResource(Res.string.hint_build)
    is NestNote.Start -> stringResource(Res.string.hint_start)
    is NestNote.Paused -> stringResource(Res.string.paused)
    is NestNote.HelperJoined -> stringResource(
        Res.string.hint_joined,
        stringResource(helper.nameText),
        stringResource(helper.jobText),
    )
    is NestNote.PowerJoined -> stringResource(
        Res.string.hint_joined,
        stringResource(power.nameText),
        stringResource(power.doesText),
    )
    is NestNote.PickWay ->
        stringResource(Res.string.hint_way, stringResource(helper.nameText))
    is NestNote.Aim -> stringResource(Res.string.power_aim, stringResource(power.nameText))
    is NestNote.Met -> stringResource(dust.metText)
}
