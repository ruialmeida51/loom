package com.eyther.lumbridge.games.upstairs.domain.counting

import com.eyther.lumbridge.games.upstairs.domain.changed
import com.eyther.lumbridge.games.upstairs.domain.climb.glance
import com.eyther.lumbridge.games.upstairs.domain.climb.here
import com.eyther.lumbridge.games.upstairs.domain.climb.swapped
import com.eyther.lumbridge.games.upstairs.domain.climbWith
import com.eyther.lumbridge.games.upstairs.domain.model.CharmDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CountSourceDomain
import com.eyther.lumbridge.games.upstairs.domain.model.FinishDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HandKindDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HeroDomain
import com.eyther.lumbridge.games.upstairs.domain.model.RuleDomain
import com.eyther.lumbridge.games.upstairs.domain.model.TrimDomain
import com.eyther.lumbridge.games.upstairs.domain.model.WaxDomain
import com.eyther.lumbridge.games.upstairs.domain.playedFirst
import com.eyther.lumbridge.games.upstairs.domain.scoreOf
import com.eyther.lumbridge.games.upstairs.domain.under
import com.eyther.lumbridge.games.upstairs.domain.with
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class HandCounterTest {

    @Test
    fun aHandIsCountedFromTheKindOverTheCardsToTheCharms() {
        val climb = climbWith(plays = "KM KP", holds = "QW")
            .with(CharmDomain.WOODEN_SPOON, CharmDomain.BOW_TIE, CharmDomain.MOON)
            .trimmed(card = 0, trim = TrimDomain.SPICED)

        val sources = climb.playedFirst(2).second.steps.map { it.source }

        assertEquals(
            listOf(
                CountSourceDomain.Hand,
                CountSourceDomain.Card(0),
                CountSourceDomain.Card(0),
                CountSourceDomain.Charm(charm = CharmDomain.BOW_TIE, card = 0),
                CountSourceDomain.Card(1),
                CountSourceDomain.Charm(charm = CharmDomain.BOW_TIE, card = 1),
                CountSourceDomain.Charm(charm = CharmDomain.MOON, card = 2),
                CountSourceDomain.Charm(CharmDomain.WOODEN_SPOON),
            ),
            sources,
        )
    }

    @Test
    fun whateverMultipliesIsWorthMoreOnTheRight() {
        val climb = climbWith("7M 7P")

        assertEquals(
            "${24 * (2 + 4) * 2}",
            climb.with(CharmDomain.WOODEN_SPOON, CharmDomain.TWO_SHEETS).scoreOf(2),
        )
        assertEquals(
            "${24 * (2 * 2 + 4)}",
            climb.with(CharmDomain.TWO_SHEETS, CharmDomain.WOODEN_SPOON).scoreOf(2),
        )
    }

    @Test
    fun charmsThatRepeatACardRepeatEverythingOnIt() {
        val climb = climbWith("KM KP")
            .with(CharmDomain.KEY, CharmDomain.LARGE_FRIEND, CharmDomain.SLEEPING_DUKE)

        // Each king three times: 10 + 6 × 10 points, and 2 doubled six times over.
        assertEquals("${70 * 2 * 64}", climb.scoreOf(2))
    }

    @Test
    fun everyTrimDoesWhatItSays() {
        val pair = climbWith("7M 7P")

        assertEquals("${64 * 2}", pair.trimmed(0, TrimDomain.STARCHED).scoreOf(2))
        assertEquals("${24 * 7}", pair.trimmed(0, TrimDomain.SPICED).scoreOf(2))
        assertEquals("${24 * 4}", pair.trimmed(0, TrimDomain.PORCELAIN).scoreOf(2))
        assertEquals("${31 * 2}", pair.trimmed(0, TrimDomain.HAUNTED).scoreOf(2))
        assertEquals(2, pair.trimmed(0, TrimDomain.GILDED).playedFirst(2).second.buttons)
        val held = climbWith(plays = "7M 7P", holds = "2W").trimmed(2, TrimDomain.COSY)
        assertEquals("${24 * 3}", held.scoreOf(2))
        // Played, it keeps nobody warm.
        assertEquals("${24 * 2}", held.scoreOf(3))
        val patched = climbWith("2W 2B").trimmed(0, TrimDomain.PATCHWORK)
        assertEquals("${14 * 5}", patched.with(CharmDomain.CACTUS_FLOWER).scoreOf(2))
    }

    @Test
    fun everyFinishAndWaxDoesWhatItSays() {
        val pair = climbWith(plays = "7M 7P", holds = "2W")
        fun finished(finish: FinishDomain) = pair.changed(0) { it.copy(finish = finish) }
        assertEquals("${74 * 2}", finished(FinishDomain.LACQUERED).scoreOf(2))
        assertEquals("${24 * 12}", finished(FinishDomain.GLITTER).scoreOf(2))
        assertEquals("${24 * 3}", finished(FinishDomain.RAINBOW).scoreOf(2))
        val spoon = pair.with(CharmDomain.WOODEN_SPOON)
        fun shiny(finish: FinishDomain) =
            spoon.copy(charms = spoon.charms.map { it.copy(finish = finish) }).scoreOf(2)
        assertEquals("${74 * 6}", shiny(FinishDomain.LACQUERED))
        assertEquals("${24 * 9}", shiny(FinishDomain.RAINBOW))
        fun sealed(card: Int, wax: WaxDomain) = pair.changed(card) { it.copy(wax = wax) }
        assertEquals(3, sealed(card = 0, wax = WaxDomain.GOLD).playedFirst(2).second.buttons)
        assertEquals("${31 * 2}", sealed(card = 0, wax = WaxDomain.RED).scoreOf(2))
        val away = sealed(card = 0, wax = WaxDomain.PURPLE)
        assertEquals(1, away.swapped(listOf(0)).treats.size)
        val blue = sealed(card = 2, wax = WaxDomain.BLUE)
        val won = blue.copy(score = blue.here.target).playedFirst(2).first
        assertEquals(2, won.level(HandKindDomain.PAIR))
    }

    @Test
    fun theDukeSplitsPointsAndMultiplierEvenly() {
        val climb = climbWith("7M 7P").copy(hero = HeroDomain.DUKE)
        val counted = climb.playedFirst(2).second
        assertEquals("169", counted.score.toString())
        assertEquals(CountSourceDomain.Fairness, counted.steps.last().source)
    }

    @Test
    fun porcelainBreaksForGoodAboutOneTimeInFour() {
        val broken = (1..400).count { luck ->
            val climb = climbWith("7M 7P").trimmed(0, TrimDomain.PORCELAIN).copy(luck = luck)
            val (after, counted) = climb.playedFirst(2)
            val gone = after.deck.none { it.id == 0 }
            assertEquals(gone, 0 in counted.broken)
            gone
        }

        assertTrue(broken in 60..140, "$broken of 400 broke")
    }

    @Test
    fun rulesTakeAwayWhatTheySay() {
        val pair = climbWith("7M 7P")

        assertEquals("24", pair.under(RuleDomain.FIRST_HAND_HALVED).scoreOf(2))
        assertEquals("${(5 + 14) * 1}", pair.under(RuleDomain.HALF_VALUE).scoreOf(2))
        assertEquals("0", pair.under(RuleDomain.FIVE_CARDS_ONLY).scoreOf(2))
        assertEquals("0", pair.after(HandKindDomain.PAIR, RuleDomain.NO_KIND_TWICE).scoreOf(2))
        assertEquals("48", pair.after(HandKindDomain.FLUSH, RuleDomain.NO_KIND_TWICE).scoreOf(2))
        assertEquals("48", pair.after(HandKindDomain.PAIR, RuleDomain.ONE_KIND_ONLY).scoreOf(2))
        assertEquals("0", pair.after(HandKindDomain.FLUSH, RuleDomain.ONE_KIND_ONLY).scoreOf(2))
        assertEquals("20", climbWith("5M 5P").under(RuleDomain.SMALL_CARDS_ASLEEP).scoreOf(2))
        val unseen = pair.under(RuleDomain.SUIT_IGNORED).copy(ignored = pair.deck[0].suit)
        assertEquals("${17 * 2}", unseen.scoreOf(2))
        val napping = pair.under(RuleDomain.CHARM_NAPS).with(CharmDomain.WOODEN_SPOON)
        assertEquals("48", napping.copy(napping = listOf(CharmDomain.WOODEN_SPOON)).scoreOf(2))
    }

    @Test
    fun aGlanceIsTheScoreAsLongAsNoCharmHasAWord() {
        for (hand in listOf("KM", "7M 7P 2W", "5M 6P 7W 8B 9M", "2M 4M 6M 8M KM")) {
            val climb = climbWith(hand)
            val glance = checkNotNull(climb.glance(climb.hand))

            assertEquals(
                climb.scoreOf(climb.hand.size),
                (glance.points * glance.multiplier).toString(),
            )
        }
    }

    @Test
    fun charmsCanGoWildWithoutLosingAButton() {
        val hand = "KM KP KW KB KM"
        val kings = climbWith(hand).with(
            CharmDomain.LARGE_FRIEND,
            CharmDomain.KEY,
            CharmDomain.RUBBER_BAND,
            CharmDomain.SLEEPING_DUKE,
            CharmDomain.LODGER,
        ).copy(swappedAway = 20 * 99, levels = mapOf(HandKindDomain.FIVE_ALIKE to 5_001))

        // 120 + 5,000 × 35 points and 17 kings of 10, times 12 + 5,000 × 3 doubled 17 times
        // over by the Duke and a hundred times more by the lodger.
        val score = kings.scoreOf(5)

        assertEquals(
            wild(points = 175_290, multiplier = 15_012),
            score,
        )
    }

    private fun ClimbDomain.trimmed(card: Int, trim: TrimDomain): ClimbDomain =
        copy(deck = deck.map { if (it.id == card) it.copy(trim = trim) else it })

    private fun ClimbDomain.after(kind: HandKindDomain, rule: RuleDomain): ClimbDomain =
        under(rule).copy(playedHere = listOf(kind))

    // 2 to the 17th times 100, which a Long still holds.
    private fun wild(points: Long, multiplier: Long): String =
        (points * multiplier * 131_072 * 100).toString()
}
