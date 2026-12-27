package com.eyther.lumbridge.games.upstairs.domain.model

/**
 * Something the house gives up for good once its goal is met. It is a hero or a charm.
 *
 * @param amount how much of [goal] it takes.
 */
enum class UnlockDomain(
    val goal: GoalDomain,
    val amount: Int,
    val hero: HeroDomain? = null,
    val charm: CharmDomain? = null,
) {
    PIP(goal = GoalDomain.STAIRS_IN_ONE_CLIMB, amount = 5, hero = HeroDomain.PIP),
    WICK(goal = GoalDomain.DIGITS_IN_ONE_HAND, amount = 5, hero = HeroDomain.WICK),
    BRAM(goal = GoalDomain.BIG_STAIRS, amount = 12, hero = HeroDomain.BRAM),
    MUG(goal = GoalDomain.CLIMBS, amount = 2, charm = CharmDomain.MUG),
    CHICK(goal = GoalDomain.CLIMBS, amount = 3, charm = CharmDomain.CHICK),
    ROCKET(goal = GoalDomain.BIG_STAIRS, amount = 3, charm = CharmDomain.ROCKET),
    MOON(goal = GoalDomain.HANDS, amount = 60, charm = CharmDomain.MOON),
    FROG(goal = GoalDomain.STRAIGHTS, amount = 6, charm = CharmDomain.FROG),
    EGG_TIMER(goal = GoalDomain.STRAIGHTS, amount = 12, charm = CharmDomain.EGG_TIMER),
    COLOUR_RUN(goal = GoalDomain.FLUSHES, amount = 10, charm = CharmDomain.COLOUR_RUN),
    HEART(goal = GoalDomain.FLUSHES, amount = 25, charm = CharmDomain.HEART),
    FAMILY_PORTRAIT(
        goal = GoalDomain.FULL_HOUSES,
        amount = 10,
        charm = CharmDomain.FAMILY_PORTRAIT,
    ),
    CANDELABRA(goal = GoalDomain.FOURS_ALIKE, amount = 3, charm = CharmDomain.CANDELABRA),
    JUMBLE_SALE(goal = GoalDomain.CHARMS_SOLD, amount = 10, charm = CharmDomain.JUMBLE_SALE),
    SEWING_BOX(goal = GoalDomain.TREATS_USED, amount = 20, charm = CharmDomain.SEWING_BOX),
    CARPET_BAG(goal = GoalDomain.SNEAKS, amount = 5, charm = CharmDomain.CARPET_BAG),
    LOOKING_GLASS(
        goal = GoalDomain.DIGITS_IN_ONE_HAND,
        amount = 6,
        charm = CharmDomain.LOOKING_GLASS,
    ),
    CROWN(goal = GoalDomain.STAIRS_IN_ONE_CLIMB, amount = 15, charm = CharmDomain.CROWN),
    SHIELD(goal = GoalDomain.BIG_STAIRS, amount = 30, charm = CharmDomain.SHIELD),
    SLEEPING_DUKE(goal = GoalDomain.CLIMBS_WON, amount = 1, charm = CharmDomain.SLEEPING_DUKE),
    LODGER(goal = GoalDomain.SECRET_HANDS, amount = 1, charm = CharmDomain.LODGER),
    LARGE_FRIEND(
        goal = GoalDomain.STAIRS_IN_ONE_CLIMB,
        amount = 27,
        charm = CharmDomain.LARGE_FRIEND,
    ),
    DUKE(goal = GoalDomain.CLIMBS_WON, amount = 1, hero = HeroDomain.DUKE),
    GHOST(goal = GoalDomain.GHOST_NOTES, amount = 5, hero = HeroDomain.GHOST),
    SOCK(goal = GoalDomain.FLUSHES, amount = 40, hero = HeroDomain.SOCK),
    LANDLORD(goal = GoalDomain.ALTERATIONS, amount = 12, hero = HeroDomain.LANDLORD),
    ALBUM(goal = GoalDomain.PARCELS_OPENED, amount = 5, charm = CharmDomain.ALBUM),
    TELESCOPE(goal = GoalDomain.PARCELS_OPENED, amount = 15, charm = CharmDomain.TELESCOPE),
    TIARA(goal = GoalDomain.GHOST_NOTES, amount = 3, charm = CharmDomain.TIARA),
    SCHOOLBAG(goal = GoalDomain.PARCELS_OPENED, amount = 30, charm = CharmDomain.SCHOOLBAG),
    SCOREBOARD(goal = GoalDomain.CLIMBS_WON, amount = 2, charm = CharmDomain.SCOREBOARD),
    PERISCOPE(goal = GoalDomain.CLIMBS_WON, amount = 3, charm = CharmDomain.PERISCOPE),
}
