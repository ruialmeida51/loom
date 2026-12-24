package com.eyther.lumbridge.games.upstairs.domain

import com.eyther.lumbridge.games.common.domain.chance.Dice
import com.eyther.lumbridge.games.upstairs.domain.climb.StairsClimb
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
    private val shopper = Shopper(stairs = stairs, skill = skill, dice = dice)

    /** Plays on until [until], or until the climb is over. */
    fun play(until: (stairs: StairsClimb) -> Boolean = { false }) {
        while (stairs.climb.page !is StairsPageDomain.Over && !until(stairs)) playOne()
    }

    /** Plays one hand, or whatever else comes next. */
    fun playOne() {
        when (stairs.climb.page) {
            is StairsPageDomain.Playing -> hands.play(stairs)
            is StairsPageDomain.Paid -> stairs.onCollected()
            is StairsPageDomain.Shop -> {
                shopper.shop()
                stairs.onWentUp()
            }
            is StairsPageDomain.TopOfTheStairs -> stairs.onKeptGoing()
            is StairsPageDomain.Over -> Unit
        }
    }
}
