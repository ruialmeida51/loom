package com.eyther.lumbridge.games.catrunner.domain.level

/** What every level is made of, from easy to hard. */
internal object KnownPieces {
    val easy: List<LevelPiece> = listOf(
        flat(
            """
                   fff      fff
                  f c f           ff
            ################   #####
            """,
        ),
        flat(
            """
                  fff      fff
                 f c f    f c f
            ######################
            """,
        ),
        flat(
            """
                        fff    fff
                 b b b          c
            ############   ###########
            """,
        ),
        flat(
            """
                 f  f     f
                  ff       ff
            ######   /####   \#####
            """,
        ),
        flat(
            """
                  fff
                 f   f       fff
                 f h f        c
            ######################
            """,
        ),
    )

    val fair: List<LevelPiece> = listOf(
        flat(
            """
                fff  fff  fff
                 c    c    c
            #####################
            """,
        ),
        flat(
            """
                 f             f
                f f    fff    f
                 h      c
            ################   ###
            """,
        ),
        flat(
            """
                 ff
                f  f      f  f
                 cc        ff
            #############   ######
            """,
        ),
        flat(
            """
                 fff      fff
                  c        c
            #########   ##########
            """,
        ),
        flat(
            """
                 fff  fff   fff

            #####   ##   ###   ####
            """,
        ),
    )

    val hard: List<LevelPiece> = listOf(
        flat(
            """
                 f         f
                f f  fff  f f
                 h    c    h
            ######################
            """,
        ),
        flat(
            """
               fff      f  f
                c        cc
            ########   #########   ####
            """,
        ),
        flat(
            """
                fff fff fff fff
                 c   c   c   c
            ######################
            """,
        ),
        flat(
            """
               f f        fff
                h          c
            ########   /########   \####
            """,
        ),
    )

    val hardest: List<LevelPiece> = listOf(
        flat(
            """
               ff ff  f f  fff
                c  c   h    c
            ######################
            """,
        ),
        flat(
            """
               f  f     f f
                cc       h
            #######   ######   #####
            """,
        ),
        flat(
            """
                fff   fff   fff  fff

            ####   ###   ###   ##   ####
            """,
        ),
    )

    val tiers: List<List<LevelPiece>> = listOf(easy, fair, hard, hardest)
}
