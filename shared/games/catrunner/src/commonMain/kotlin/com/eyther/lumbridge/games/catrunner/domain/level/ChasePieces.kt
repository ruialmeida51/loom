package com.eyther.lumbridge.games.catrunner.domain.level

/** Fátima is right behind and throws what she has. */
internal object ChasePieces {
    val chases: List<LevelPiece> = listOf(
        flat(
            """
                fff    fff    fff
                 t      t      t
            ########################
            """,
        ),
        flat(
            """
                fff     fff   fff
                 t             t
            ###########   ##########
            """,
        ),
        flat(
            """
                fff  fff  fff  fff
                 t    t    t    t
            ########################
            """,
        ),
        flat(
            """
                fff  fff  fff  fff  fff
                 t         t         t
            #########   /######   \#######
            """,
        ),
        flat(
            """
                fff fff fff   fff  fff
                 t   t   t          t
            #################   #########
            """,
        ),
    )
}
