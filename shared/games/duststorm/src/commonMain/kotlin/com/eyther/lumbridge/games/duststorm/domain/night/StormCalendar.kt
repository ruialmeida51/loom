package com.eyther.lumbridge.games.duststorm.domain.night

import com.eyther.lumbridge.games.common.domain.chance.Dice
import com.eyther.lumbridge.games.duststorm.domain.StormTuning

private const val CROWNS_LATE = 8

/** Decides who turns up when: the crowd, crowned ones, whole herds, and whoever is in charge. */
internal class StormCalendar(
    private val field: StormField,
    private val crowd: StormCrowd,
    private val dice: Dice,
) {
    private var crownIn = StormTuning.crownWait(field.night)
    private var herdIn = StormTuning.FIRST_HERD
    private var company = StormTuning.company(night = field.night, roll = 0f)

    fun bringIn(seconds: Float) {
        crowd.fillUp(seconds)
        crownIn -= seconds
        if (crownIn <= 0) bringCrowns()
        herdIn -= seconds
        if (herdIn <= 0) bringHerd()
        val next = StormTuning.company(night = field.night, roll = 0f)
        if (next != company && field.night.seconds < StormTuning.DAWN) {
            company = next
            field.news += StormNews.NewCompany(next)
        }
        bringBoss()
    }

    private fun bringCrowns() {
        crownIn = StormTuning.crownWait(field.night)
        val late = ((field.minutes - CROWNS_LATE) / 3).toInt().coerceAtLeast(0)
        repeat(if (field.night.endless) 1 + late else 1) { crowd.addCrowned() }
        field.news += StormNews.Crowned
    }

    private fun bringHerd() {
        herdIn = StormTuning.herdWait(field.night)
        val closing = field.minutes > StormTuning.RINGS_FROM && dice.chance(0.4f)
        if (closing) crowd.addRing() else crowd.addStampede()
        field.news += if (closing) StormNews.Ring else StormNews.Stampede
    }

    private fun bringBoss() {
        val met = field.night.bosses
        val bosses = field.night.room.bosses
        val due = StormTuning.bossTimes.getOrNull(met)
            ?: (StormTuning.DAWN + (met - StormTuning.bossTimes.size + 1) * 120)
        if (field.night.seconds < due) return
        val boss = bosses.getOrNull(met) ?: dice.pick(bosses)
        field.night = field.night.copy(bosses = met + 1)
        crowd.addBoss(boss)
        field.news += StormNews.BossAwake(boss)
    }
}
