package com.eyther.lumbridge.games.common.data.sound

import com.eyther.lumbridge.games.common.domain.sound.GameMusicDomain

/**
 * How the tunes are cut. A file holds a little more than one round, so any stretch as long as the
 * loop joins up with itself, wherever it starts.
 */
internal object MusicLoop {
    const val PER_SECOND = 32_000

    // Behind the silence that an encoder puts in front.
    const val START = 4_096

    /** As `tools/sounds/loops.py` prints it, to the very sample. */
    fun lengthOf(music: GameMusicDomain): Int = when (music) {
        GameMusicDomain.CALM -> 1_616_842
        GameMusicDomain.BATTLE -> 827_585
        GameMusicDomain.MIDNIGHT -> 2_129_125
        GameMusicDomain.FREEWAY -> 3_314_532
        GameMusicDomain.WEDNESDAY -> 2_413_735
        GameMusicDomain.OILED -> 2_580_475
        GameMusicDomain.URBANIA -> 834_784
        GameMusicDomain.FUNKED -> 706_207
    }
}
