package com.eyther.lumbridge.games.duststorm.domain.model

/**
 * What fires by itself.
 *
 * @param mate the thing that has to be in the bag before this can evolve.
 */
enum class StormWeaponDomain(val mate: StormItemDomain) {
    SPINES(StormItemDomain.MITTENS),
    STEAM(StormItemDomain.FAIRY_LIGHTS),
    LIGHT(StormItemDomain.SPRING),
    BROOM(StormItemDomain.SPOON),
    DUCKS(StormItemDomain.SLIPPERS),
    MARBLES(StormItemDomain.LUCKY_BUTTON),
    TOAST(StormItemDomain.HONEY),
    FORKS(StormItemDomain.RUBBER_BAND),
    HANGER(StormItemDomain.POCKETS),
    PUDDLE(StormItemDomain.COFFEE),
    ROBOT(StormItemDomain.PIGGY_BANK),
    CUSHION(StormItemDomain.CARDIGAN),
    ALARM(StormItemDomain.DOORBELL),
    TORCH(StormItemDomain.BATTERY),
}
