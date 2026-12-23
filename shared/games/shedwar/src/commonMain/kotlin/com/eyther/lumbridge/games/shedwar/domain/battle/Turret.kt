package com.eyther.lumbridge.games.shedwar.domain.battle

import com.eyther.lumbridge.games.shedwar.domain.ShedTuning
import com.eyther.lumbridge.games.shedwar.domain.model.AgeDomain

class Turret internal constructor(val age: AgeDomain) {
    internal val hit = ShedTuning.TURRET_HIT * ShedTuning.power(age)
    internal var untilShot = 0f
}
