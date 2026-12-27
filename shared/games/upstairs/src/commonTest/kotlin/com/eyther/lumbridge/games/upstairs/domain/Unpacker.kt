package com.eyther.lumbridge.games.upstairs.domain

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.items
import com.eyther.lumbridge.games.upstairs.domain.StairsBot.Skill
import com.eyther.lumbridge.games.upstairs.domain.climb.StairsClimb
import com.eyther.lumbridge.games.upstairs.domain.climb.canKeep
import com.eyther.lumbridge.games.upstairs.domain.climb.favourite
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ParcelItemDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsPageDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.treat

/** Takes the best thing out of a parcel. */
internal class Unpacker(private val stairs: StairsClimb, private val skill: Skill) {
    fun open(page: StairsPageDomain.Parcel) {
        val climb = stairs.climb
        val best = page.items
            .map { item -> item to climb.picksFor(item) }
            .filter { (item, picked) -> climb.canKeep(item = item, picked = picked.size) }
            .maxByOrNull { (item, _) -> if (skill == Skill.CARELESS) 0 else climb.worth(item) }
        if (best == null || skill != Skill.CARELESS && climb.worth(best.first) == 0) {
            stairs.onParcelLeft()
        } else {
            stairs.onItemKept(item = best.first, picked = best.second)
        }
    }

    private fun ClimbDomain.picksFor(item: ParcelItemDomain): List<Int> = when (item) {
        is ParcelItemDomain.Treat -> picksFor(item.treat)
        else -> emptyList()
    }

    // More is better, and 0 is better left where it is.
    private fun ClimbDomain.worth(item: ParcelItemDomain): Int = when (item) {
        is ParcelItemDomain.Card ->
            listOfNotNull(item.card.trim, item.card.wax, item.card.finish).size
        is ParcelItemDomain.Charm -> 1 + item.offer.charm.rules.rarity.ordinal +
            if (item.offer.finish == null) 0 else 1
        is ParcelItemDomain.Lesson -> if (item.kind == favourite) MOST else level(item.kind)
        is ParcelItemDomain.Treat -> when {
            !isGood(item.treat) -> 0
            item.treat.effect.cards > 0 -> 2
            else -> 1
        }
    }

    private companion object {
        const val MOST = 99
    }
}
