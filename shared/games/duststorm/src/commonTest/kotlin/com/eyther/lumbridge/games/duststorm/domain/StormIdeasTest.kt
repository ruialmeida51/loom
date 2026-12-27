package com.eyther.lumbridge.games.duststorm.domain

import com.eyther.lumbridge.games.common.domain.chance.Dice
import com.eyther.lumbridge.games.duststorm.domain.model.StormArmDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormHeroDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormIdeaDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormItemDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormNightDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormPickDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormWeaponDomain
import com.eyther.lumbridge.games.duststorm.domain.night.StormBag
import com.eyther.lumbridge.games.duststorm.domain.night.StormNight
import com.eyther.lumbridge.games.duststorm.domain.night.StormPage
import com.eyther.lumbridge.games.duststorm.domain.night.StormRules
import com.eyther.lumbridge.games.duststorm.domain.night.StormWay
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class StormIdeasTest {
    private val start = StormNightDomain(hero = StormHeroDomain.MOSS, life = 100f)

    @Test
    fun aNightStartsWithABadIdeaOnceThereAreAny() {
        val night = night(start, hasIdeas = true)
        night.onFrame(seconds = 0.03f, way = StormWay.Still)
        val ideas = assertIs<StormPage.Idea>(night.page).ideas

        // Closing the app does not cost the choice.
        assertEquals(0, night.kept().thought)
        night.onIdea(ideas.first())

        assertEquals(setOf(ideas.first()), night.progress.ideas)
        assertEquals(1, night.kept().thought)
        assertEquals(StormPage.Walking, night.page)
    }

    @Test
    fun withoutHavingFoundThemThereAreNone() {
        val night = night(start, hasIdeas = false)
        night.onFrame(seconds = 0.03f, way = StormWay.Still)

        assertEquals(StormPage.Walking, night.page)
    }

    @Test
    fun thinSkinHalvesTheLifeThereIs() {
        val night = night(start.copy(life = 80f), hasIdeas = true)
        night.onFrame(seconds = 0.001f, way = StormWay.Still)
        night.onIdea(StormIdeaDomain.THIN_SKIN)

        assertEquals(40f, night.progress.life, absoluteTolerance = 0.1f)
        assertEquals(50f, night.rules.mostLife)
    }

    @Test
    fun everyIdeaChangesTheRulesOrTheNight() {
        val plain = figures(emptySet())
        val elsewhere = setOf(
            StormIdeaDomain.LEFTOVERS,
            StormIdeaDomain.MAGNETIC,
            StormIdeaDomain.PETTY,
            StormIdeaDomain.HOARDER,
        )
        for (idea in StormIdeaDomain.entries - elsewhere) {
            assertNotEquals(plain, figures(setOf(idea)), "$idea changes nothing")
        }
    }

    @Test
    fun leftoversTakeOthersWithThem() {
        assertTrue(cleared(StormIdeaDomain.LEFTOVERS) > cleared(null))
    }

    @Test
    fun whatWasSentAwayIsNotOfferedAgain() {
        val night = night(start.copy(owed = 1, refusals = 1), hasIdeas = false)
        night.onFrame(seconds = 0.03f, way = StormWay.Still)
        val pick = assertIs<StormPage.Level>(night.page).picks.first()

        night.onRefuse(pick)

        assertEquals(setOf(pick), night.progress.refused)
        assertEquals(0, night.progress.refusals)
        val bag = StormBag(weapons = StormWeaponDomain.entries, dice = Dice(seed = 3))
        repeat(300) { assertFalse(pick in bag.deal(night.progress)) }
    }

    @Test
    fun onlyWhatIsCarriedCanBeSentAway() {
        val full = start.copy(
            owed = 1,
            refusals = 1,
            weapons = StormWeaponDomain.entries.take(StormTuning.MOST_WEAPONS)
                .associateWith { StormArmDomain(level = 5) },
            items = StormItemDomain.entries.take(StormTuning.MOST_ITEMS)
                .associateWith { it.most },
        )
        val night = night(full, hasIdeas = false)
        night.onFrame(seconds = 0.03f, way = StormWay.Still)
        val picks = assertIs<StormPage.Level>(night.page).picks
        val biscuit = picks.first { !it.canBeRefused }

        night.onRefuse(biscuit)

        assertEquals(1, night.progress.refusals)
        assertEquals(StormPage.Level(picks), night.page)
    }

    @Test
    fun aSecondTapChoosesNothingElse() {
        val night = night(start.copy(owed = 1), hasIdeas = true)
        night.onFrame(seconds = 0.03f, way = StormWay.Still)
        val ideas = assertIs<StormPage.Idea>(night.page).ideas
        night.onIdea(ideas.first())
        night.onFrame(seconds = 0.03f, way = StormWay.Still)
        assertEquals(StormPage.Walking, night.page)

        repeat(12) { night.onFrame(seconds = 0.03f, way = StormWay.Still) }
        val picks = assertIs<StormPage.Level>(night.page).picks
        val other = StormWeaponDomain.entries.map(StormPickDomain::Weapon).first { it !in picks }
        night.onPick(other)

        assertEquals(StormPage.Level(picks), night.page)
        assertEquals(setOf(StormHeroDomain.MOSS.weapon), night.progress.weapons.keys)
    }

    private fun night(start: StormNightDomain, hasIdeas: Boolean) = StormNight(
        start = start,
        upgrades = emptyMap(),
        weapons = StormWeaponDomain.entries,
        hasIdeas = hasIdeas,
        dice = Dice(seed = 2),
    )

    private fun figures(ideas: Set<StormIdeaDomain>): List<Float> =
        listOf(true, false).flatMap { still ->
            val rules = StormRules(
                upgrades = emptyMap(),
                night = start.copy(ideas = ideas),
                still = still,
            )
            listOf(
                rules.luck,
                rules.luckyTimes.toFloat(),
                rules.extra.toFloat(),
                rules.wait,
                rules.stays,
                rules.harm,
                rules.mostLife,
                rules.reach,
                rules.buttonWorth,
            )
        }

    private fun cleared(idea: StormIdeaDomain?): Int {
        val night = night(
            start = start.copy(
                life = 10_000f,
                seconds = 300f,
                bosses = 1,
                ideas = setOfNotNull(idea),
                weapons = mapOf(StormWeaponDomain.LIGHT to StormArmDomain(level = 5)),
            ),
            hasIdeas = false,
        )
        repeat(30 * 25) {
            if (night.page is StormPage.Level) night.onSkip()
            night.onFrame(seconds = 1 / 30f, way = StormWay.Still)
        }
        return night.progress.cleared
    }
}
