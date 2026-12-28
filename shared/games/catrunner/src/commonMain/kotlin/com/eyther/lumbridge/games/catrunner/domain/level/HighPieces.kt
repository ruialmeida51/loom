package com.eyther.lumbridge.games.catrunner.domain.level

/** A high road with more to find, and a low one that always gets there. */
internal object HighPieces {
    val highs: List<LevelPiece> = listOf(
        tall(
            """
                      ffffff
                     ========    p
                 ff          ff       ff
                ====        ====     =====
                      c     c    fff   c
            ##################################
            """,
        ),
        tall(
            """
                          fffff
                         =======
                  bbb           fff   bbb
                 =====        =====  =====
                ff     c        c        fff
            #########   #######   #############
            """,
        ),
        tall(
            """
                           ff  ff
                          =======
                       p         fff
                  fff           =====
                 =====                 c
                     c  c  c      c
            ################################
            """,
        ),
        tall(
            """
                 f   f  f   f


                 c   c  c   c
            ######################
            """,
        ),
        tall(
            """
                  f    f    f

                ff   ff   ff
            ########   ##   ########
            """,
        ),
    )
}
