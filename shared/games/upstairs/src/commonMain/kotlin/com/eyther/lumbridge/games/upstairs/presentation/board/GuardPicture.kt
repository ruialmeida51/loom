package com.eyther.lumbridge.games.upstairs.presentation.board

import com.eyther.lumbridge.games.upstairs.domain.model.GuardDomain
import com.eyther.lumbridge.games.upstairs.domain.model.RuleDomain

internal val GuardDomain.picture: Picture
    get() = when (this) {
        GuardDomain.DUST -> Picture(sprite = "bunny", scale = 2.0f)
        GuardDomain.SOCK -> Picture(sprite = "sock", scale = 2.0f)
        GuardDomain.CLUMP -> Picture(sprite = "clump", scale = 2.0f)
        GuardDomain.MOTH -> Picture(sprite = "moth", scale = 1.8f)
        GuardDomain.SHEET -> Picture(sprite = "boo_cream", scale = 1.5f)
        GuardDomain.SOMETHING_LARGE -> Picture("big_bun")
    }

internal val RuleDomain.picture: Picture
    get() = when (this) {
        RuleDomain.SUIT_IGNORED -> Picture("picture")
        RuleDomain.FIRST_HAND_HALVED -> Picture("duke")
        RuleDomain.FACES_HIDDEN -> Picture(sprite = "odd_cream", scale = 1.5f)
        RuleDomain.NO_KIND_TWICE -> Picture("cabinet")
        RuleDomain.ONE_KIND_ONLY -> Picture("left_sock")
        RuleDomain.FIVE_CARDS_ONLY -> Picture("bulbs_0")
        RuleDomain.NO_SWAPS -> Picture(sprite = "coffin", scale = 1.5f)
        RuleDomain.TWO_HANDS -> Picture(sprite = "boo_coral", scale = 1.4f)
        RuleDomain.SMALLER_HAND -> Picture("under")
        RuleDomain.TOLL -> Picture("purse")
        RuleDomain.HALF_VALUE -> Picture(sprite = "steam", scale = 1.6f)
        RuleDomain.CARDS_TAKEN -> Picture(sprite = "odd_plum", scale = 1.4f)
        RuleDomain.SMALL_CARDS_ASLEEP -> Picture("nanny")
        RuleDomain.KINDS_FORGOTTEN -> Picture(sprite = "eye", scale = 1.6f)
        RuleDomain.MORE_POINTS -> Picture(sprite = "big_bun", scale = 1.25f)
        RuleDomain.CHARM_NAPS -> Picture("ghost")
        RuleDomain.SUIT_CHANGES -> Picture("landlord")
        RuleDomain.CHARMS_NAP -> Picture(sprite = "boo_cream", scale = 1.7f)
        RuleDomain.DOUBLE_POINTS -> Picture("stair")
    }
