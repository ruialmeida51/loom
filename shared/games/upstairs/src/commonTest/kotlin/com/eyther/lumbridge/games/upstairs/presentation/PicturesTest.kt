package com.eyther.lumbridge.games.upstairs.presentation

import com.eyther.lumbridge.games.upstairs.domain.climb.stairAt
import com.eyther.lumbridge.games.upstairs.domain.model.AlterationDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CharmDomain
import com.eyther.lumbridge.games.upstairs.domain.model.FinishDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HeroDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ParcelDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ParcelKindDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ParcelSizeDomain
import com.eyther.lumbridge.games.upstairs.domain.model.RankDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StickerDomain
import com.eyther.lumbridge.games.upstairs.domain.model.SuitDomain
import com.eyther.lumbridge.games.upstairs.domain.model.TreatDomain
import com.eyther.lumbridge.games.upstairs.domain.model.TrimDomain
import com.eyther.lumbridge.games.upstairs.domain.model.UnlockDomain
import com.eyther.lumbridge.games.upstairs.domain.model.WaxDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.presentation.board.LESSON_PICTURE
import com.eyther.lumbridge.games.upstairs.presentation.board.picture
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.test.runTest

/** Everything the game asks its sheet for is on it. A name that is not stops the game. */
class PicturesTest {

    @Test
    fun everythingHasItsPicture() = runTest {
        val drawn = Res.readBytes("files/pixels/stairs.txt").decodeToString().lines()
            .map { it.substringBefore(' ') }
            .toSet()
        assertEquals(emptySet(), names().toSet() - drawn)
    }

    private fun names(): List<String> = buildList {
        addAll(CharmDomain.entries.map { it.picture })
        addAll(TreatDomain.entries.map { it.picture })
        addAll(HeroDomain.entries.map { it.picture })
        addAll(AlterationDomain.entries.map { it.picture })
        addAll(WaxDomain.entries.map { it.picture })
        addAll(StickerDomain.entries.map { it.picture })
        addAll(UnlockDomain.entries.map { it.picture })
        addAll((1..600).map { stairAt(seed = 3, number = it).picture })
        addAll(TrimDomain.entries.map { "paper_${it.name.lowercase()}" })
        for (kind in ParcelKindDomain.entries) {
            addAll(ParcelSizeDomain.entries.map { ParcelDomain(kind = kind, size = it).picture })
        }
        for (suit in SuitDomain.entries.map { it.name.lowercase() }) {
            addAll(RankDomain.entries.map { "face_${it.name.lowercase()}_$suit" })
            addAll(Letters.map { "letter_${it}_$suit" })
        }
        for (finish in FinishDomain.entries - FinishDomain.SEE_THROUGH) {
            val name = finish.name.lowercase()
            addAll((0..5).flatMap { listOf("card_${name}_$it", "charm_${name}_$it") })
        }
        addAll(Others)
    }

    private companion object {
        // The ranks in English and in Portuguese.
        val Letters = (2..10).map { "$it" } + "ajqkvdr".map { "$it" }
        val Others = listOf(
            LESSON_PICTURE,
            "paper",
            "back",
            "button",
            "candle",
            "card_ring",
            "card_veil",
            "card_see_through",
            "charm_ring",
            "charm_veil",
            "charm_see_through",
            "locked",
            "scene",
            "wall",
        )
    }
}
