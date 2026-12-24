package com.eyther.lumbridge.games.upstairs.presentation.board

import com.eyther.lumbridge.games.upstairs.domain.model.TreatDomain

internal val TreatDomain.picture: Picture
    get() = when (this) {
        TreatDomain.CARBON_PAPER -> Picture("carbon")
        TreatDomain.PEDAL_BIN -> Picture("bin")
        TreatDomain.CACTUS_JUICE -> Picture("juice")
        TreatDomain.COLD_TEA -> Picture("cold_tea")
        TreatDomain.LAMP_OIL -> Picture("oil")
        TreatDomain.FLOOR_WAX -> Picture("wax")
        TreatDomain.YEAST -> Picture("yeast")
        TreatDomain.HAND_MIRROR -> Picture("mirror")
        TreatDomain.STARCH -> Picture("starch")
        TreatDomain.HOT_SAUCE -> Picture("sauce")
        TreatDomain.NEEDLE_AND_THREAD -> Picture("needle")
        TreatDomain.PORCELAIN_GLAZE -> Picture("glaze")
        TreatDomain.OUIJA_BOARD -> Picture("ouija")
        TreatDomain.GOLD_LEAF -> Picture("gold")
        TreatDomain.WOOLLY_JUMPER -> Picture("jumper")
        TreatDomain.PIGGY_BANK -> Picture("piggy")
        TreatDomain.MYSTERY_PARCEL -> Picture("mystery")
        TreatDomain.SECOND_WIND -> Picture("wind")
    }
