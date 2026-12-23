package com.eyther.lumbridge.games.upstairs.domain.climb

import com.eyther.lumbridge.games.upstairs.domain.StairsTuning
import com.eyther.lumbridge.games.upstairs.domain.firstDeck
import com.eyther.lumbridge.games.upstairs.domain.model.CardDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HeldCardDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HeroDomain
import kotlinx.datetime.LocalDate

/** @param day is set for the climb everyone gets that day. It is never a harder one. */
internal fun newClimb(hero: HeroDomain, creaks: Int, seed: Int, day: LocalDate?): ClimbDomain {
    val kept = if (day == null) creaks else 0
    val fluff = if (kept >= StairsTuning.CREAK_FLUFF) 1 else 0
    return ClimbDomain(
        hero = hero,
        seed = seed,
        life = StairsTuning.LIFE,
        mostLife = StairsTuning.LIFE,
        deck = hero.firstDeck + List(fluff) { HeldCardDomain(CardDomain.FLUFF) },
        buttons = StairsTuning.FIRST_BUTTONS,
        creaks = kept,
        day = day,
    )
}
