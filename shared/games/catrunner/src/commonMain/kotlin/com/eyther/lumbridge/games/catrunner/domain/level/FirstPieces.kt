package com.eyther.lumbridge.games.catrunner.domain.level

/** What only the first level has: one thing at a time, with a sign that says what to do. */
internal object FirstPieces {
    val tap: LevelPiece = flat(
        """
                 fff
          1     f c f
        ##################
        """,
    )

    val hold: LevelPiece = flat(
        """
                 fff
                f   f

          2       h
        ##################
        """,
    )

    val slide: LevelPiece = flat(
        """
          3     ffwffff
        ##################
        """,
    )

    val gap: LevelPiece = flat(
        """
               fff

        #######   #####
        """,
    )

    val dash: LevelPiece = flat(
        """
                  fff
                 f   ff
          4              ff
        ########     ######
        """,
    )

    val slam: LevelPiece = flat(
        """
           5
                 b     b     b
        ##########################
        """,
    )
}
