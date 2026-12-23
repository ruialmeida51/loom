package com.eyther.lumbridge.games.shedwar.presentation.board

import com.eyther.lumbridge.games.shedwar.domain.model.AgeDomain
import com.eyther.lumbridge.games.shedwar.domain.model.SpecialDomain

/** All the writing of a war, looked up before it starts because a board cannot. */
internal class WarWords(
    private val lines: Map<GnomeLine, String>,
    private val ages: Map<AgeDomain, String>,
    private val specials: Map<SpecialDomain, String>,
) {
    fun line(line: GnomeLine): String = lines.getValue(line)

    fun age(age: AgeDomain): String = ages.getValue(age)

    fun special(special: SpecialDomain): String = specials.getValue(special)
}
