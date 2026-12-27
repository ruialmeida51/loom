package com.eyther.lumbridge.games.upstairs.domain

import com.eyther.lumbridge.games.common.domain.chance.Dice
import com.eyther.lumbridge.games.upstairs.domain.climb.StairsClimb
import com.eyther.lumbridge.games.upstairs.domain.climb.here
import com.eyther.lumbridge.games.upstairs.domain.climb.shop
import com.eyther.lumbridge.games.upstairs.domain.model.StairsPageDomain

/**
 * Plays a climb the way a person would, going only by what is on the screen.
 *
 * @param skill what it does with the cards and in the shop.
 */
internal class StairsBot(val stairs: StairsClimb, private val skill: Skill) {

    enum class Skill { CARELESS, SENSIBLE, STRONG }

    private val dice = Dice(stairs.climb.seed)
    private val hands = HandChooser(skill)
    private val unpacker = Unpacker(stairs = stairs, skill = skill)
    private val shopper = Shopper(stairs = stairs, skill = skill, dice = dice)

    /** Plays on until [until], or until the climb is over. */
    fun play(until: (stairs: StairsClimb) -> Boolean = { false }) {
        while (stairs.climb.page !is StairsPageDomain.Over && !until(stairs)) playOne()
    }

    /** Plays one hand, or whatever else comes next. */
    fun playOne() {
        when (val page = stairs.climb.page) {
            is StairsPageDomain.Choosing -> choose()
            is StairsPageDomain.Parcel -> unpacker.open(page)
            is StairsPageDomain.Playing -> hands.play(stairs)
            is StairsPageDomain.Paid -> stairs.onCollected()
            is StairsPageDomain.Shop -> {
                shopper.shop()
                // What was in a parcel comes first.
                if (stairs.climb.shop != null) stairs.onWentUp()
            }
            is StairsPageDomain.TopOfTheStairs -> stairs.onKeptGoing()
            is StairsPageDomain.Over -> Unit
        }
    }

    // Nobody who thinks about it gives up a whole table for what lies on the way.
    private fun choose() {
        val sneaks = skill == Skill.CARELESS && dice.below(SNEAKS) == 0
        if (sneaks && !stairs.climb.here.isBig) stairs.onSneaked() else stairs.onStarted()
    }

    private companion object {
        const val SNEAKS = 12
    }
}
