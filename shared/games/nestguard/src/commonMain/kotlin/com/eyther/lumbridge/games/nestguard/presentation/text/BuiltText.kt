package com.eyther.lumbridge.games.nestguard.presentation.text

import androidx.compose.runtime.Composable
import com.eyther.lumbridge.games.nestguard.domain.model.BuiltDomain
import com.eyther.lumbridge.games.nestguard.generated.resources.Res
import com.eyther.lumbridge.games.nestguard.generated.resources.helper_level
import com.eyther.lumbridge.games.nestguard.generated.resources.helper_way
import com.eyther.lumbridge.games.nestguard.generated.resources.spot_asleep
import com.eyther.lumbridge.games.nestguard.generated.resources.spot_free
import com.eyther.lumbridge.games.nestguard.generated.resources.spot_taken
import com.eyther.lumbridge.games.nestguard.generated.resources.spot_way
import com.eyther.lumbridge.games.nestguard.presentation.viewmodel.contracts.SpotGlance
import org.jetbrains.compose.resources.stringResource

/** Who stands there and how far they got, such as Brenda, level 2. */
@Composable
internal fun BuiltDomain.titleText(): String {
    val name = stringResource(helper.nameText)
    val chosen = way
    return if (chosen == null) {
        stringResource(Res.string.helper_level, name, level)
    } else {
        stringResource(Res.string.helper_way, name, stringResource(chosen.nameText))
    }
}

/** @param number of the spot, from 1. */
@Composable
internal fun SpotGlance.labelText(number: Int): String {
    val helper = built ?: return stringResource(Res.string.spot_free, number)
    val name = stringResource(helper.helper.nameText)
    val chosen = helper.way
    return when {
        asleep -> stringResource(Res.string.spot_asleep, name)
        chosen == null -> stringResource(Res.string.spot_taken, number, name, helper.level)
        else -> stringResource(Res.string.spot_way, number, name, stringResource(chosen.nameText))
    }
}
