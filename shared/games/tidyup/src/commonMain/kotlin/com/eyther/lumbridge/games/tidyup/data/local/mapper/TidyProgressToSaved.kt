package com.eyther.lumbridge.games.tidyup.data.local.mapper

import com.eyther.lumbridge.games.tidyup.data.local.model.SavedCupboard
import com.eyther.lumbridge.games.tidyup.data.local.model.SavedThing
import com.eyther.lumbridge.games.tidyup.data.local.model.SavedTidy
import com.eyther.lumbridge.games.tidyup.domain.model.CupboardDomain
import com.eyther.lumbridge.games.tidyup.domain.model.TidyProgressDomain

internal fun TidyProgressDomain.toSaved(): SavedTidy = SavedTidy(
    nextCupboard = nextCupboard,
    thingsPutRight = thingsPutRight,
    wallLength = wallLength,
    finds = finds.map { it.name },
    cupboard = cupboard?.toSaved(),
    wallCupboard = wallCupboard?.toSaved(),
)

private fun CupboardDomain.toSaved() = SavedCupboard(
    number = number,
    seed = seed,
    shelves = shelves.map { shelf ->
        shelf.things.map { thing ->
            SavedThing(id = thing.id, flipped = thing.flipped, tilt = thing.tilt)
        }
    },
    foundOnShelf = hidden.shelf,
    foundTaken = hidden.taken,
    moves = moves,
    chain = chain,
    points = points,
)
