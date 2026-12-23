package com.eyther.lumbridge.games.upstairs.domain.climb

import com.eyther.lumbridge.games.common.domain.chance.Dice
import com.eyther.lumbridge.games.upstairs.domain.StairsTuning
import com.eyther.lumbridge.games.upstairs.domain.model.CardDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.DoorDomain
import com.eyther.lumbridge.games.upstairs.domain.model.FoeDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HeroDomain
import com.eyther.lumbridge.games.upstairs.domain.model.KeepsakeDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsRecordDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StallItemDomain
import com.eyther.lumbridge.games.upstairs.domain.model.WareDomain

/** Decides what is behind the doors: rooms, foes, finds and what is for sale. */
internal class HouseBuilder(private val dice: Dice) {

    fun rooms(): List<List<DoorDomain>> {
        val first = List(StairsTuning.LANES) { DoorDomain.PLAIN }
        val second = withFight(row(StairsTuning.MiddleDoors))
        val third = withFight(withBreathing(row(StairsTuning.MiddleDoors)))
        val last = row(StairsTuning.LastDoors)
        val tea = if (DoorDomain.TEA in last) last else last.with(MIDDLE, DoorDomain.TEA)
        return listOf(first, second, third, tea)
    }

    fun foes(door: DoorDomain, floor: Int, row: Int): List<FoeDomain> = when {
        door == DoorDomain.BOSS ->
            listOf(StairsTuning.Bosses[floor % StairsTuning.Bosses.size])
        door == DoorDomain.BREATHING -> listOf(dice.pick(StairsTuning.Breathing))
        floor == 0 && row == 0 -> dice.pick(StairsTuning.FirstFoes)
        else -> dice.pick(StairsTuning.Foes)
    }

    /** Different cards, more often than not in the hero's own colour. */
    fun cards(count: Int, hero: HeroDomain): List<CardDomain> {
        val all = CardDomain.entries.filterNot { it == CardDomain.FLUFF }
        val offered = mutableListOf<CardDomain>()
        while (offered.size < count) {
            val card = dice.pick(all)
            if (card in offered) continue
            val wanted = card.suit == hero.suit || dice.chance(StairsTuning.OWN_SUIT_CHANCE)
            if (wanted) offered += card
        }
        return offered
    }

    fun keepsakes(
        count: Int,
        climb: ClimbDomain,
        record: StairsRecordDomain,
    ): List<KeepsakeDomain> =
        dice.shuffle(KeepsakeDomain.entries.filter { !climb.has(it) && record.has(it) })
            .take(count)

    fun stall(climb: ClimbDomain, record: StairsRecordDomain): List<StallItemDomain> {
        val cards = cards(count = StairsTuning.CARDS_OFFERED, hero = climb.hero).map { card ->
            StallItemDomain(ware = WareDomain.Card(card), price = price(StairsTuning.CardPrices))
        }
        val keepsakes = keepsakes(count = 1, climb = climb, record = record).map { keepsake ->
            StallItemDomain(
                ware = WareDomain.Keepsake(keepsake),
                price = price(StairsTuning.KeepsakePrices),
            )
        }
        val loseCard = StallItemDomain(
            ware = WareDomain.LoseCard,
            price = StairsTuning.LOSE_CARD_PRICE,
        )
        return cards + keepsakes + loseCard
    }

    private fun price(range: IntRange) = range.first + dice.below(range.last - range.first + 1)

    private fun row(doors: List<DoorDomain>) = List(StairsTuning.LANES) { dice.pick(doors) }

    private fun withBreathing(row: List<DoorDomain>): List<DoorDomain> {
        if (DoorDomain.BREATHING in row) return row
        val side = if (dice.chance(EVEN)) 0 else row.lastIndex
        return row.with(side, DoorDomain.BREATHING)
    }

    private fun withFight(row: List<DoorDomain>) =
        if (DoorDomain.PLAIN in row) row else row.with(MIDDLE, DoorDomain.PLAIN)

    private fun List<DoorDomain>.with(lane: Int, door: DoorDomain) =
        mapIndexed { index, old -> if (index == lane) door else old }

    private companion object {
        const val MIDDLE = 1
        const val EVEN = 0.5f
    }
}
