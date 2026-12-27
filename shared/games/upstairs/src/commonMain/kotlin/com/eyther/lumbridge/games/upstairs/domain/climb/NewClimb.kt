package com.eyther.lumbridge.games.upstairs.domain.climb

import kotlinx.datetime.LocalDate
import com.eyther.lumbridge.games.upstairs.domain.StairsTuning
import com.eyther.lumbridge.games.upstairs.domain.model.AlterationDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CardDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CharmDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HeroDomain
import com.eyther.lumbridge.games.upstairs.domain.model.RankDomain
import com.eyther.lumbridge.games.upstairs.domain.model.SuitDomain
import com.eyther.lumbridge.games.upstairs.domain.model.TroubleDomain

/** A climb in front of its first stair. */
fun newClimb(
    hero: HeroDomain,
    seed: Int,
    locked: Set<CharmDomain> = emptySet(),
    trouble: TroubleDomain = TroubleDomain.NONE,
    day: LocalDate? = null,
): ClimbDomain {
    val rules = StairsTuning.hero(hero)
    val deck = SuitDomain.entries.indices
        .map { rules.suits[it % rules.suits.size] }
        .flatMap { suit -> RankDomain.entries.map { rank -> rank to suit } }
        .filter { (rank, _) -> rules.faces || !rank.isFace }
        .mapIndexed { id, (rank, suit) -> CardDomain(id = id, rank = rank, suit = suit) }
    val firsts = AlterationDomain.entries.filter { it.after == null }
    val dice = dice(seed = seed, chance = Chance.ALTERATIONS, stair = 0)
    return ClimbDomain(
        hero = hero,
        seed = seed,
        luck = seed,
        deck = deck,
        firstDeck = deck.size,
        buttons = rules.buttons,
        treats = rules.treats,
        alterations = dice.shuffle(firsts).take(rules.alterations).toSet(),
        locked = locked,
        trouble = trouble,
        day = day,
    ).withAlterationsOnSale()
}
