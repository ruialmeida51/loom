package com.eyther.lumbridge.games.shedwar.domain.model

enum class FighterDomain(val age: AgeDomain, val role: RoleDomain) {
    DAMP_NEWT(age = AgeDomain.STONE, role = RoleDomain.QUICK),
    SLING_FROG(age = AgeDomain.STONE, role = RoleDomain.FAR),
    WOOLLY_AUNT(age = AgeDomain.STONE, role = RoleDomain.BIG),
    NEW_GHOST(age = AgeDomain.HAUNT, role = RoleDomain.QUICK),
    COLD_SKELETON(age = AgeDomain.HAUNT, role = RoleDomain.FAR),
    EMPTY_ARMOUR(age = AgeDomain.HAUNT, role = RoleDomain.BIG),
    HEDGE_SQUIRE(age = AgeDomain.PAWS, role = RoleDomain.QUICK),
    CARROT_ARCHER(age = AgeDomain.PAWS, role = RoleDomain.FAR),
    SIR_BADGER(age = AgeDomain.PAWS, role = RoleDomain.BIG),
    EIGHT_BIT_HEN(age = AgeDomain.ARCADE, role = RoleDomain.QUICK),
    PLAYER_TWO(age = AgeDomain.ARCADE, role = RoleDomain.FAR),
    ANGRY_CABINET(age = AgeDomain.ARCADE, role = RoleDomain.BIG),
    SPOON_VISITOR(age = AgeDomain.STARS, role = RoleDomain.QUICK),
    AGENT_NOBODY(age = AgeDomain.STARS, role = RoleDomain.FAR),
    LONG_LEGS(age = AgeDomain.STARS, role = RoleDomain.BIG);

    companion object {
        fun of(age: AgeDomain, role: RoleDomain): FighterDomain =
            entries.first { it.age == age && it.role == role }
    }
}
