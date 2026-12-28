package com.eyther.lumbridge.games.catrunner.domain.level

/** Down again. A slam goes through loose planks. */
internal object DropPieces {
    val under: LevelPiece = tall(
        """
              ff          ff
        ########------#########

                  G
               =======^^
        """,
    )

    val drops: List<LevelPiece> = listOf(
        tall(
            """
                ff
            #######
                      fff
                   #######
                             ff
                          ########
            """,
        ),
        tall(
            """
                 fff   p    p     f
            ########
                       c
                    #######       f

                           ##############
            """,
        ),
        tall(
            """
                   fff
            ######------
                   b  b
                  ------
                   b  b    ff
                  #################
            """,
        ),
    )
}
