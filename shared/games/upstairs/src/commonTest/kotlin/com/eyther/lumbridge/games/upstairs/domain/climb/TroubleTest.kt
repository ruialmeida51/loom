package com.eyther.lumbridge.games.upstairs.domain.climb

import com.eyther.lumbridge.games.upstairs.domain.StairsTuning
import com.eyther.lumbridge.games.upstairs.domain.climbWith
import com.eyther.lumbridge.games.upstairs.domain.model.CharmDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CharmOfferDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HeroDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsPageDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsRecordDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StickerDomain
import com.eyther.lumbridge.games.upstairs.domain.model.TroubleDomain
import com.eyther.lumbridge.games.upstairs.domain.playedFirst
import com.eyther.lumbridge.games.upstairs.domain.scoreOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class TroubleTest {

    @Test
    fun everyStepIsHarderThanTheOneBefore() {
        fun climb(trouble: TroubleDomain) =
            newClimb(hero = HeroDomain.MOSS, seed = 9, trouble = trouble)
        assertEquals(3, climb(TroubleDomain.NONE).here.pay)
        assertEquals(0, climb(TroubleDomain.STINGY).here.pay)
        val targets = listOf(TroubleDomain.NONE, TroubleDomain.STEEP, TroubleDomain.STEEPER)
            .map { climb(it).copy(stair = 22).here.target }
        assertEquals(targets.sorted().distinct(), targets)
        val swaps = climb(TroubleDomain.STICKY).startStair().swaps
        assertEquals(swaps - 1, climb(TroubleDomain.TIRED).startStair().swaps)
    }

    @Test
    fun stickersComeOneAfterTheOther() {
        fun stickers(trouble: TroubleDomain) = (1..80).flatMap { seed ->
            val climb = newClimb(hero = HeroDomain.MOSS, seed = seed, trouble = trouble)
            checkNotNull(climb.atShop().shop).charms.flatMap { it.stickers }
        }.toSet()
        assertEquals(emptySet(), stickers(TroubleDomain.STEEP))
        assertEquals(setOf(StickerDomain.STUCK), stickers(TroubleDomain.STEEPER))
        assertEquals(StickerDomain.entries.toSet(), stickers(TroubleDomain.RENT))
    }

    @Test
    fun aStuckCharmStaysAFadingOneGoesQuietAndARentedOneCosts() {
        val climb = climbWith("7M 7P")
        fun with(sticker: StickerDomain) = climb.withCharm(
            CharmOfferDomain(charm = CharmDomain.WOODEN_SPOON, stickers = setOf(sticker)),
        )
        val stuck = StairsClimb(
            record = StairsRecordDomain(),
            climb = with(StickerDomain.STUCK),
        )
        stuck.onCharmSold(CharmDomain.WOODEN_SPOON)
        assertEquals(1, stuck.climb.charms.size)
        var fading = with(StickerDomain.FADING)
        repeat(StairsTuning.STAIRS_BEFORE_FADED) {
            assertEquals("144", fading.scoreOf(2))
            fading = fading.copy(charms = fading.won().charms)
        }
        assertEquals("48", fading.scoreOf(2))
        val paid = assertIs<StairsPageDomain.Paid>(with(StickerDomain.RENTED).won().page)
        assertEquals(StairsTuning.RENT, paid.pay.rent)
    }

    @Test
    fun aHeroWhoGotToTheTopCanAskForOneStepMore() {
        val record = StairsRecordDomain()
        assertEquals(TroubleDomain.NONE, record.mostTrouble(HeroDomain.MOSS))
        val won = record.won(newClimb(hero = HeroDomain.MOSS, seed = 1))
        assertEquals(TroubleDomain.STINGY, won.mostTrouble(HeroDomain.MOSS))
        assertEquals(TroubleDomain.NONE, won.mostTrouble(HeroDomain.PIP))
        val last = won.won(
            newClimb(hero = HeroDomain.MOSS, seed = 1, trouble = TroubleDomain.RENT),
        )
        assertEquals(TroubleDomain.RENT, last.mostTrouble(HeroDomain.MOSS))
    }

    private fun ClimbDomain.won(): ClimbDomain =
        copy(score = here.target).playedFirst(1).first
}
