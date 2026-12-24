package com.eyther.lumbridge.games.nestguard.presentation.text

import com.eyther.lumbridge.games.nestguard.domain.model.DustDomain
import com.eyther.lumbridge.games.nestguard.generated.resources.Res
import com.eyther.lumbridge.games.nestguard.generated.resources.boss_big_bun
import com.eyther.lumbridge.games.nestguard.generated.resources.boss_duke
import com.eyther.lumbridge.games.nestguard.generated.resources.boss_left_sock
import com.eyther.lumbridge.games.nestguard.generated.resources.dust_bundle
import com.eyther.lumbridge.games.nestguard.generated.resources.dust_bunny
import com.eyther.lumbridge.games.nestguard.generated.resources.dust_clump
import com.eyther.lumbridge.games.nestguard.generated.resources.dust_crumb
import com.eyther.lumbridge.games.nestguard.generated.resources.dust_moth
import com.eyther.lumbridge.games.nestguard.generated.resources.dust_nurse
import com.eyther.lumbridge.games.nestguard.generated.resources.dust_sneak
import com.eyther.lumbridge.games.nestguard.generated.resources.dust_sock
import com.eyther.lumbridge.games.nestguard.generated.resources.met_big_bun
import com.eyther.lumbridge.games.nestguard.generated.resources.met_bundle
import com.eyther.lumbridge.games.nestguard.generated.resources.met_bunny
import com.eyther.lumbridge.games.nestguard.generated.resources.met_clump
import com.eyther.lumbridge.games.nestguard.generated.resources.met_crumb
import com.eyther.lumbridge.games.nestguard.generated.resources.met_duke
import com.eyther.lumbridge.games.nestguard.generated.resources.met_left_sock
import com.eyther.lumbridge.games.nestguard.generated.resources.met_moth
import com.eyther.lumbridge.games.nestguard.generated.resources.met_nurse
import com.eyther.lumbridge.games.nestguard.generated.resources.met_sneak
import com.eyther.lumbridge.games.nestguard.generated.resources.met_sock
import org.jetbrains.compose.resources.StringResource

internal val DustDomain.nameText: StringResource
    get() = when (this) {
        DustDomain.BUNNY -> Res.string.dust_bunny
        DustDomain.CRUMB -> Res.string.dust_crumb
        DustDomain.SOCK -> Res.string.dust_sock
        DustDomain.BUNDLE -> Res.string.dust_bundle
        DustDomain.CLUMP -> Res.string.dust_clump
        DustDomain.MOTH -> Res.string.dust_moth
        DustDomain.NURSE -> Res.string.dust_nurse
        DustDomain.SNEAK -> Res.string.dust_sneak
        DustDomain.BIG_BUN -> Res.string.boss_big_bun
        DustDomain.LEFT_SOCK -> Res.string.boss_left_sock
        DustDomain.DUKE -> Res.string.boss_duke
    }

internal val DustDomain.metText: StringResource
    get() = when (this) {
        DustDomain.BUNNY -> Res.string.met_bunny
        DustDomain.CRUMB -> Res.string.met_crumb
        DustDomain.SOCK -> Res.string.met_sock
        DustDomain.BUNDLE -> Res.string.met_bundle
        DustDomain.CLUMP -> Res.string.met_clump
        DustDomain.MOTH -> Res.string.met_moth
        DustDomain.NURSE -> Res.string.met_nurse
        DustDomain.SNEAK -> Res.string.met_sneak
        DustDomain.BIG_BUN -> Res.string.met_big_bun
        DustDomain.LEFT_SOCK -> Res.string.met_left_sock
        DustDomain.DUKE -> Res.string.met_duke
    }
