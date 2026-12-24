package com.eyther.lumbridge.games.nestguard.presentation.text

import com.eyther.lumbridge.games.nestguard.domain.model.HelperDomain
import com.eyther.lumbridge.games.nestguard.generated.resources.Res
import com.eyther.lumbridge.games.nestguard.generated.resources.hero_bram
import com.eyther.lumbridge.games.nestguard.generated.resources.hero_bram_job
import com.eyther.lumbridge.games.nestguard.generated.resources.hero_moss
import com.eyther.lumbridge.games.nestguard.generated.resources.hero_moss_job
import com.eyther.lumbridge.games.nestguard.generated.resources.hero_pip
import com.eyther.lumbridge.games.nestguard.generated.resources.hero_pip_job
import com.eyther.lumbridge.games.nestguard.generated.resources.hero_wick
import com.eyther.lumbridge.games.nestguard.generated.resources.hero_wick_job
import org.jetbrains.compose.resources.StringResource

internal val HelperDomain.nameText: StringResource
    get() = when (this) {
        HelperDomain.MOSS -> Res.string.hero_moss
        HelperDomain.PIP -> Res.string.hero_pip
        HelperDomain.WICK -> Res.string.hero_wick
        HelperDomain.BRAM -> Res.string.hero_bram
    }

internal val HelperDomain.jobText: StringResource
    get() = when (this) {
        HelperDomain.MOSS -> Res.string.hero_moss_job
        HelperDomain.PIP -> Res.string.hero_pip_job
        HelperDomain.WICK -> Res.string.hero_wick_job
        HelperDomain.BRAM -> Res.string.hero_bram_job
    }
