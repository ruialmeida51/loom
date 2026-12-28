package com.eyther.lumbridge.games.catrunner.domain.level

/** What one level is about. Each idea starts easy and gets harder. */
internal object IdeaPieces {
    val ledges: List<LevelPiece> = listOf(
        flat(
            """
                    ffff
                   ======
                  ff  c   c   b
            ##########################
            """,
        ),
        flat(
            """
                       ffff
                      ======  f
                 ===  fff
                      c    h   c
            ##########################
            """,
        ),
        flat(
            """
                  fff     ff     fff
                 =====   ====   =====
                                     c
            ######                ########
            """,
        ),
    )

    val washing: List<LevelPiece> = listOf(
        flat(
            """
                            fff
                 ffwfff      c
            ######################
            """,
        ),
        flat(
            """
                fff
                 c    ffwfff
            ######################
            """,
        ),
        flat(
            """
                                 fff
                 ffwfff ffwfff    c
            ##########################
            """,
        ),
        flat(
            """
               fff
                c   ffwff     ffwff
            ############   ###########
            """,
        ),
    )

    val pigeons: List<LevelPiece> = listOf(
        flat(
            """
                     ff
                   ff   ff
                      p
            #######       #######
            """,
        ),
        flat(
            """
                  ff  ff  ff
                     p  p
            ######          ######
            """,
        ),
        flat(
            """
               fff     ff  fff  ff
                c         p   p
            ###########         #######
            """,
        ),
        flat(
            """
                  ff  fff fff  ff
                     p   p   p
            #######             ######
            """,
        ),
    )

    val dashes: List<LevelPiece> = listOf(
        flat(
            """
                    fff
                   f   ff

            #######     #########
            """,
        ),
        flat(
            """
                          fff
                fff      f   ff
                 c                ff
            ############     ########
            """,
        ),
        flat(
            """
                  fff         fff
                 f   ff      f   ff

            #####     #######     #####
            """,
        ),
        flat(
            """
                        fff
                f f    f   ff     fff
                 h                 c
            ###########     ############
            """,
        ),
    )

    val awnings: List<LevelPiece> = listOf(
        flat(
            """
                       fff
                      f   f

            ######  AA     ########
            """,
        ),
        flat(
            """

                    ff      ff
                   f   f   f   f

            #####  AA     AA     #######
            """,
        ),
        flat(
            """
                          ff      ff
                fff      f  f    f  f     fff
                 c                         c
            ##########  AA     AA     #########
            """,
        ),
    )

    val chimneys: List<LevelPiece> = listOf(
        flat(
            """
                 f       f
                f f     f f
                 h       h
            ####################
            """,
        ),
        flat(
            """
               f f      f f
                h        h     ff
            ##########   /#####   \####
            """,
        ),
        flat(
            """
                f   f     ff
               f f f f   f  f
                h   h     cc
            ###################
            """,
        ),
    )

    val ideas: List<List<LevelPiece>> = listOf(
        ledges,
        washing,
        pigeons,
        dashes,
        awnings,
        chimneys,
    )
}
