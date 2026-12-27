package com.eyther.lumbridge.games.upstairs.domain.climb

import com.eyther.lumbridge.games.upstairs.domain.StairsTuning
import com.eyther.lumbridge.games.upstairs.domain.model.AlterationDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsPageDomain
import com.eyther.lumbridge.games.upstairs.domain.model.WHOLE

val ClimbDomain.alterationPrice: Int get() = reduced(StairsTuning.ALTERATION_PRICE)

fun ClimbDomain.canBuy(alteration: AlterationDomain): Boolean =
    alteration in onSale && canPay(alterationPrice)

/** Another one that could be built is for sale from now on, next to those that are already. */
internal fun ClimbDomain.withAlterationsOnSale(more: Int = 1): ClimbDomain {
    val dice = dice(
        seed = seed,
        chance = Chance.ALTERATIONS,
        stair = stair,
        turn = onSale.size + 1,
    )
    val free = dice.shuffle(AlterationDomain.entries).filter { alteration ->
        val after = alteration.after
        !has(alteration) && alteration !in onSale && (after == null || has(after))
    }
    return copy(onSale = onSale + free.take(more))
}

internal fun ClimbDomain.bought(alteration: AlterationDomain): ClimbDomain = copy(
    buttons = buttons - alterationPrice,
    alterations = alterations + alteration,
    onSale = onSale - alteration,
)

// Whether whoever guards the big stair of this floor can be complained away now.
val ClimbDomain.canComplain: Boolean
    get() {
        val heard = has(AlterationDomain.TENANTS_UNION) ||
            has(AlterationDomain.COMPLAINTS_BOX) && !hasComplained
        return page is StairsPageDomain.Choosing && heard && canPay(StairsTuning.RULE_PRICE)
    }

internal fun ClimbDomain.complained(): ClimbDomain = copy(
    buttons = buttons - StairsTuning.RULE_PRICE,
    rulesPassed = rulesPassed + 1,
    hasComplained = true,
)

/** What something of this [price] costs while there is a sale on. */
internal fun ClimbDomain.reduced(price: Int): Int {
    val off = when {
        has(AlterationDomain.CLEARANCE_SIGN) -> StairsTuning.CLEARANCE
        has(AlterationDomain.SALE_SIGN) -> StairsTuning.SALE
        else -> 0
    }
    return if (price == 0) 0 else (price * (WHOLE - off) / WHOLE).coerceAtLeast(1)
}
