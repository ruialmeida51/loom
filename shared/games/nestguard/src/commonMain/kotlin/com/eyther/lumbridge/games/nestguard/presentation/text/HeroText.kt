package com.eyther.lumbridge.games.nestguard.presentation.text

import com.eyther.lumbridge.games.nestguard.domain.model.HeroDomain
import com.eyther.lumbridge.games.nestguard.generated.resources.Res
import com.eyther.lumbridge.games.nestguard.generated.resources.hero_bram
import com.eyther.lumbridge.games.nestguard.generated.resources.hero_bram_job
import com.eyther.lumbridge.games.nestguard.generated.resources.hero_bram_move
import com.eyther.lumbridge.games.nestguard.generated.resources.hero_bram_move_job
import com.eyther.lumbridge.games.nestguard.generated.resources.hero_moss
import com.eyther.lumbridge.games.nestguard.generated.resources.hero_moss_job
import com.eyther.lumbridge.games.nestguard.generated.resources.hero_moss_move
import com.eyther.lumbridge.games.nestguard.generated.resources.hero_moss_move_job
import com.eyther.lumbridge.games.nestguard.generated.resources.hero_pip
import com.eyther.lumbridge.games.nestguard.generated.resources.hero_pip_job
import com.eyther.lumbridge.games.nestguard.generated.resources.hero_pip_move
import com.eyther.lumbridge.games.nestguard.generated.resources.hero_pip_move_job
import com.eyther.lumbridge.games.nestguard.generated.resources.hero_wick
import com.eyther.lumbridge.games.nestguard.generated.resources.hero_wick_job
import com.eyther.lumbridge.games.nestguard.generated.resources.hero_wick_move
import com.eyther.lumbridge.games.nestguard.generated.resources.hero_wick_move_job
import org.jetbrains.compose.resources.StringResource

internal val HeroDomain.nameText: StringResource
    get() = when (this) {
        HeroDomain.PIP -> Res.string.hero_pip
        HeroDomain.MOSS -> Res.string.hero_moss
        HeroDomain.WICK -> Res.string.hero_wick
        HeroDomain.BRAM -> Res.string.hero_bram
    }

internal val HeroDomain.jobText: StringResource
    get() = when (this) {
        HeroDomain.PIP -> Res.string.hero_pip_job
        HeroDomain.MOSS -> Res.string.hero_moss_job
        HeroDomain.WICK -> Res.string.hero_wick_job
        HeroDomain.BRAM -> Res.string.hero_bram_job
    }

internal val HeroDomain.moveText: StringResource
    get() = when (this) {
        HeroDomain.PIP -> Res.string.hero_pip_move
        HeroDomain.MOSS -> Res.string.hero_moss_move
        HeroDomain.WICK -> Res.string.hero_wick_move
        HeroDomain.BRAM -> Res.string.hero_bram_move
    }

internal val HeroDomain.moveJobText: StringResource
    get() = when (this) {
        HeroDomain.PIP -> Res.string.hero_pip_move_job
        HeroDomain.MOSS -> Res.string.hero_moss_move_job
        HeroDomain.WICK -> Res.string.hero_wick_move_job
        HeroDomain.BRAM -> Res.string.hero_bram_move_job
    }
