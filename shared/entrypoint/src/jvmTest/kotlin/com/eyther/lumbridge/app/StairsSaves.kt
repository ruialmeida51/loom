package com.eyther.lumbridge.app

private const val CARDS_IN_SUIT = 13

/** Climbs of Up the Stairs to carry on with. */
internal object StairsSaves {
    /** Three sevens and two queens, among the cards that are held. */
    val FullHouse = listOf(5, 18, 31, 10, 49)

    private val Suits = listOf("MOSS", "PIP", "WICK", "BRAM")
    private val Ranks = listOf(
        "TWO",
        "THREE",
        "FOUR",
        "FIVE",
        "SIX",
        "SEVEN",
        "EIGHT",
        "NINE",
        "TEN",
        "JACK",
        "QUEEN",
        "KING",
        "ACE",
    )
    private const val Table = """{"charms":[],"offers":[{"charm":"WOODEN_SPOON"},
        {"charm":"ROCKET","finish":"GLITTER"},{"charm":"HEART","finish":"SEE_THROUGH"}],
        "treats":["HOT_SAUCE","CARBON_PAPER"],"lessons":["PAIR","FLUSH"],"looks":0,
        "parcels":[{"kind":"TREATS","size":"HUGE"},{"kind":"CARDS","size":"SMALL"}]}"""
    private val Hand = FullHouse + listOf(41, 13, 34)

    /** The seventh stair, with a hand that beats it. */
    fun fullHouse(): String = save(
        stair = 7,
        score = 860,
        hands = 3,
        charms = """{"charm":"CANDLE"},{"charm":"CACTUS_FLOWER"},{"charm":"KEY"},
            {"charm":"PEPPER"},{"charm":"MUSIC_BOX"}""",
        playedHere = """"FULL_HOUSE"""",
    )

    /** The ghost's table before a big stair. */
    fun shop(): String = save(
        stair = 8,
        score = 2_550,
        hands = 1,
        charms = """{"charm":"CANDLE"},{"charm":"HONEY","grown":9},{"charm":"PEPPER"}""",
        shop = Table,
    )

    /** An open parcel of treats, with cards to use them on. */
    fun parcel(): String = save(
        stair = 8,
        score = 2_550,
        hands = 1,
        charms = """{"charm":"CANDLE","finish":"RAINBOW"},{"charm":"HONEY","grown":9}""",
        parcel = """{"parcel":{"kind":"TREATS","size":"HUGE"},"items":[{"treat":"HOT_SAUCE"},
            {"treat":"YEAST"},{"treat":"PIGGY_BANK"},{"treat":"GOLD_LEAF"},{"treat":"ECHO"}],
            "left":2,"shop":$Table}""",
    )

    /** One hand left on a big stair, and a long way to go. */
    fun lastHand(): String = save(
        stair = 9,
        score = 1_200,
        hands = 1,
        charms = """{"charm":"CANDLE"},{"charm":"THIMBLE"},{"charm":"DUCK"}""",
    )

    private fun save(
        stair: Int,
        score: Int,
        hands: Int,
        charms: String,
        playedHere: String = "",
        shop: String? = null,
        parcel: String? = null,
    ): String {
        val deck = Suits.flatMapIndexed { suit, name ->
            Ranks.mapIndexed { rank, value ->
                val id = suit * CARDS_IN_SUIT + rank
                val trim = if (id == Hand.last()) ""","trim":"SPICED"""" else ""
                """{"id":$id,"rank":"$value","suit":"$name"$trim}"""
            }
        }
        val pile = deck.indices - Hand.toSet()
        return """
            {"hero":"MOSS","unlocked":["PIP","CHICK","MUG","ROCKET"],"highestStair":17,
            "bestHand":"48210","goals":{"STAIRS_IN_ONE_CLIMB":17,"CLIMBS":9,"BIG_STAIRS":11,
            "HANDS":214,"STRAIGHTS":4,"FLUSHES":7,"DIGITS_IN_ONE_HAND":5},
            "hints":["PICK","PLAY","SWAP","SHOP"],
            "climbNow":{"hero":"MOSS","seed":5,"luck":5,"deck":$deck,"firstDeck":52,
            "stair":$stair,"climbed":${stair - 1},"score":"$score","hands":$hands,"swaps":2,
            "hand":$Hand,"pile":$pile,"charms":[$charms],"treats":["HAND_MIRROR"],"buttons":12,
            "levels":{"PAIR":2},"played":{"PAIR":6,"FULL_HOUSE":2,"FLUSH":3},
            "playedHere":[$playedHere],"napping":[],"locked":[],"swappedAway":11,"sneaks":0,
            "bestHand":"3180","endless":false,"shop":$shop,"parcel":$parcel,
            "onSale":["SALE_SIGN"],"alterations":["SAVINGS_JAR"]}}
        """.trimIndent()
    }
}
