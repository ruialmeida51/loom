package com.eyther.lumbridge.games.catrunner.domain.run

import com.eyther.lumbridge.games.catrunner.domain.model.LooseThingDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RoofDomain

/** A roof, and what hangs over it and over the gap before it. */
internal data class BuiltRoof(val roof: RoofDomain, val loose: List<LooseThingDomain>)
