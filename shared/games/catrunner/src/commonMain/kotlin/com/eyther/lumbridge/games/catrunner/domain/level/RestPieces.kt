package com.eyther.lumbridge.games.catrunner.domain.level

/** Room to breathe, a power, or a secret that has an easier way past it. */
internal object RestPieces {
    val rests: List<LevelPiece> = listOf(
        flat(
            """
                 b  b  b  fff
            ####################
            """,
        ),
        flat(
            """
                ffff  b b b
            ####################
            """,
        ),
    )

    val power: LevelPiece = flat(
        """
                 o
             fff
        ####################
        """,
    )

    val secrets: List<LevelPiece> = listOf(
        flat(
            """
                       G
                      ff

                    p
            ######################
            """,
        ),
        flat(
            """
                      ff  G
                     ===
                 ===  fff
                       c
            #######################
            """,
        ),
        flat(
            """
                  ff   G
                 ===
                     ffwfff
            ######################
            """,
        ),
        flat(
            """
                          G
                      f  f


            #######  AA     ########
            """,
        ),
        flat(
            """
                            G
                           f
                fff      p    fff
                 c             c
            #########################
            """,
        ),
    )
}
