package com.eyther.lumbridge.games.nestguard.presentation.text

import com.eyther.lumbridge.games.nestguard.domain.model.UpgradeDomain
import com.eyther.lumbridge.games.nestguard.generated.resources.Res
import com.eyther.lumbridge.games.nestguard.generated.resources.fix_bristles
import com.eyther.lumbridge.games.nestguard.generated.resources.fix_bristles_does
import com.eyther.lumbridge.games.nestguard.generated.resources.fix_bulb
import com.eyther.lumbridge.games.nestguard.generated.resources.fix_bulb_does
import com.eyther.lumbridge.games.nestguard.generated.resources.fix_jar
import com.eyther.lumbridge.games.nestguard.generated.resources.fix_jar_does
import com.eyther.lumbridge.games.nestguard.generated.resources.fix_kettle
import com.eyther.lumbridge.games.nestguard.generated.resources.fix_kettle_does
import com.eyther.lumbridge.games.nestguard.generated.resources.fix_spines
import com.eyther.lumbridge.games.nestguard.generated.resources.fix_spines_does
import com.eyther.lumbridge.games.nestguard.generated.resources.fix_whistle
import com.eyther.lumbridge.games.nestguard.generated.resources.fix_whistle_does
import org.jetbrains.compose.resources.StringResource

internal val UpgradeDomain.nameText: StringResource
    get() = when (this) {
        UpgradeDomain.SPINES -> Res.string.fix_spines
        UpgradeDomain.KETTLE -> Res.string.fix_kettle
        UpgradeDomain.BULB -> Res.string.fix_bulb
        UpgradeDomain.BRISTLES -> Res.string.fix_bristles
        UpgradeDomain.WHISTLE -> Res.string.fix_whistle
        UpgradeDomain.JAR -> Res.string.fix_jar
    }

internal val UpgradeDomain.doesText: StringResource
    get() = when (this) {
        UpgradeDomain.SPINES -> Res.string.fix_spines_does
        UpgradeDomain.KETTLE -> Res.string.fix_kettle_does
        UpgradeDomain.BULB -> Res.string.fix_bulb_does
        UpgradeDomain.BRISTLES -> Res.string.fix_bristles_does
        UpgradeDomain.WHISTLE -> Res.string.fix_whistle_does
        UpgradeDomain.JAR -> Res.string.fix_jar_does
    }
