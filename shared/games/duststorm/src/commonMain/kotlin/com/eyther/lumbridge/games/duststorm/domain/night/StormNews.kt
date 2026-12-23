package com.eyther.lumbridge.games.duststorm.domain.night

import com.eyther.lumbridge.games.duststorm.domain.model.StormBossDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormCompanyDomain

/** Something worth a line of text. */
sealed interface StormNews {
    data object BulbGone : StormNews
    data class NewCompany(val company: StormCompanyDomain) : StormNews
    data class BossAwake(val boss: StormBossDomain) : StormNews
    data object Crowned : StormNews
    data class Combo(val count: Int) : StormNews
    data object GotUp : StormNews
    data object Magnet : StormNews
    data object Duster : StormNews
    data object NoDawn : StormNews
}
