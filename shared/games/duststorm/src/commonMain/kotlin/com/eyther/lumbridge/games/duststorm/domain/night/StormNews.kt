package com.eyther.lumbridge.games.duststorm.domain.night

import com.eyther.lumbridge.games.duststorm.domain.model.StormBossDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormCompanyDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormItemDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormRoomDomain

/** Something worth a line of text. */
sealed interface StormNews {
    data class Started(val room: StormRoomDomain) : StormNews
    data class NewCompany(val company: StormCompanyDomain) : StormNews
    data class BossAwake(val boss: StormBossDomain) : StormNews
    data class Lying(val item: StormItemDomain) : StormNews
    data class Combo(val count: Int) : StormNews
    data object Crowned : StormNews
    data object Stampede : StormNews
    data object Ring : StormNews
    data object GotUp : StormNews
    data object Magnet : StormNews
    data object Duster : StormNews
    data object Clock : StormNews
    data object Chilli : StormNews
    data object NoDawn : StormNews
}
