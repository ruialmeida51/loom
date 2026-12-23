package com.eyther.lumbridge.games.tidyup.data.local.mapper

import androidx.compose.runtime.getValue
import com.eyther.lumbridge.games.tidyup.data.local.model.SavedCupboard
import com.eyther.lumbridge.games.tidyup.data.local.model.SavedThing
import com.eyther.lumbridge.games.tidyup.data.local.model.SavedTidy
import com.eyther.lumbridge.games.tidyup.domain.cupboard.CupboardFiller
import com.eyther.lumbridge.games.tidyup.domain.model.CupboardDomain
import com.eyther.lumbridge.games.tidyup.domain.model.FindDomain
import com.eyther.lumbridge.games.tidyup.domain.model.ShelfDomain
import com.eyther.lumbridge.games.tidyup.domain.model.StoodThingDomain
import com.eyther.lumbridge.games.tidyup.domain.model.TidyProgressDomain
import kotlinx.coroutines.flow.firstOrNull

internal fun SavedTidy.toDomain(): TidyProgressDomain = TidyProgressDomain(
    nextCupboard = nextCupboard,
    thingsPutRight = thingsPutRight,
    wallLength = wallLength,
    finds = finds.mapNotNull { name -> FindDomain.entries.firstOrNull { it.name == name } }
        .toSet(),
    cupboard = cupboard?.toDomain(),
    wallCupboard = wallCupboard?.toDomain(),
)

// Null when a newer version fills it another way: then the person gets a fresh one.
private fun SavedCupboard.toDomain(): CupboardDomain? {
    val filled = CupboardFiller(seed).fill(number)
    val things = filled.shelves.flatMap(ShelfDomain::things).associateBy(StoodThingDomain::id)
    val saved = shelves.flatten()
    val same = shelves.size == filled.shelves.size && saved.size == things.size &&
        saved.map(SavedThing::id).toSet() == things.keys
    if (!same) return null
    return filled.copy(
        shelves = filled.shelves.zip(shelves) { shelf, stood ->
            shelf.copy(
                things = stood.map { place ->
                    things.getValue(place.id).copy(flipped = place.flipped, tilt = place.tilt)
                },
            )
        },
        hidden = filled.hidden.copy(shelf = foundOnShelf, taken = foundTaken),
        moves = moves,
        chain = chain,
        points = points,
    )
}
