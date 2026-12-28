package com.eyther.lumbridge.games.catrunner.domain.level

/** Up to the roofs above. */
internal object ClimbPieces {
    val climbs: List<LevelPiece> = listOf(
        tall(
            """
                             fff
                            #######
                     fff
                    ########

            ########
            """,
        ),
        tall(
            """
                               ffff
                              ======
                       bb           fff
                      =====        #######
                  fff    ##########
            #############
            """,
        ),
        tall(
            """
                                 fff
                        ff     ##########
                      #######
                   ff
            ########
            """,
        ),
        tall(
            """
                          ffG
                         =====
                               fff
                       ###############
                    f
                    f
            ######  AA
            """,
        ),
        tall(
            """
                            fff
                           ########
                        ###
                     ###
                  ###
            ######
            """,
        ),
    )
}
