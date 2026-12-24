package com.eyther.lumbridge.games.upstairs.domain.climb

import com.eyther.lumbridge.games.upstairs.domain.StairsTuning
import com.eyther.lumbridge.games.upstairs.domain.model.CardDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CharmDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HeroDomain
import com.eyther.lumbridge.games.upstairs.domain.model.RankDomain
import kotlinx.datetime.LocalDate

/** A climb on its first stair, with the cards already dealt. */
fun newClimb(
    hero: HeroDomain,
    seed: Int,
    locked: Set<CharmDomain> = emptySet(),
    day: LocalDate? = null,
): ClimbDomain {
    val rules = StairsTuning.hero(hero)
    val deck = HeroDomain.entries
        .flatMap { suit -> RankDomain.entries.map { rank -> rank to suit } }
        .filter { (rank, _) -> rules.faces || !rank.isFace }
        .mapIndexed { id, (rank, suit) -> CardDomain(id = id, rank = rank, suit = suit) }
    return ClimbDomain(
        hero = hero,
        seed = seed,
        luck = seed,
        deck = deck,
        firstDeck = deck.size,
        buttons = rules.buttons,
        locked = locked,
        day = day,
    ).startStair()
}
