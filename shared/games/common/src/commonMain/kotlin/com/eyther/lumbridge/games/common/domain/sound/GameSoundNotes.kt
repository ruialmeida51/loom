package com.eyther.lumbridge.games.common.domain.sound

private const val C5 = 523.25f
private const val E5 = 659.25f
private const val G5 = 783.99f
private const val A5 = 880f
private const val C6 = 1046.5f
private const val E6 = 1318.5f
private const val G6 = 1568f

// What each noise is made of. How loud a note is only matters next to the others in its noise.
// Nothing starts below what the loudspeaker of a phone can play.
internal val GameSoundDomain.notes: List<SoundNote>
    get() = when (this) {
        GameSoundDomain.TAP -> listOf(round(from = 900f, to = 620f, seconds = 0.05f, loud = 0.4f))
        GameSoundDomain.PICK_UP ->
            listOf(round(from = 420f, to = 640f, seconds = 0.08f, loud = 0.4f))
        GameSoundDomain.PUT_DOWN -> listOf(
            round(from = 340f, to = 190f, seconds = 0.11f, loud = 0.6f),
            hiss(from = 1_800f, seconds = 0.03f, loud = 0.16f),
        )
        GameSoundDomain.POP -> listOf(
            round(from = 380f, to = 860f, seconds = 0.08f, loud = 0.55f),
            hiss(from = 3_500f, seconds = 0.02f, loud = 0.12f),
        )
        GameSoundDomain.CHIME -> bells(C5, G5, seconds = 0.42f, apart = 0.05f)
        GameSoundDomain.COIN -> bells(A5, E6, seconds = 0.24f, apart = 0.055f)
        GameSoundDomain.SWISH -> listOf(
            hiss(from = 700f, to = 3_800f, seconds = 0.17f, loud = 0.34f, rise = 0.07f),
        )
        GameSoundDomain.THUMP -> listOf(
            round(from = 270f, to = 95f, seconds = 0.2f, loud = 0.85f),
            hiss(from = 900f, seconds = 0.05f, loud = 0.25f),
        )
        GameSoundDomain.CRASH -> listOf(
            hiss(from = 5_200f, to = 1_100f, seconds = 0.26f, loud = 0.42f),
            round(from = 2_300f, to = 1_900f, seconds = 0.1f, loud = 0.16f),
            round(from = 3_100f, to = 2_700f, seconds = 0.09f, start = 0.04f, loud = 0.12f),
        )
        GameSoundDomain.REFUSE -> listOf(
            reedy(from = 196f, seconds = 0.09f, loud = 0.3f),
            reedy(from = 156f, seconds = 0.13f, start = 0.1f, loud = 0.3f),
        )
        GameSoundDomain.OUCH -> listOf(
            reedy(from = 440f, to = 130f, seconds = 0.26f, loud = 0.4f),
            hiss(from = 1_200f, seconds = 0.06f, loud = 0.25f),
        )
        GameSoundDomain.JUMP -> listOf(round(from = 300f, to = 700f, seconds = 0.13f, loud = 0.38f))
        GameSoundDomain.LAND -> listOf(
            round(from = 280f, to = 160f, seconds = 0.07f, loud = 0.4f),
            hiss(from = 1_100f, seconds = 0.04f, loud = 0.12f),
        )
        GameSoundDomain.SPARKLE ->
            bells(E6, G6, C6 * 2, E6 * 2, seconds = 0.3f, apart = 0.045f, loud = 0.2f)
        GameSoundDomain.LEVEL_UP -> bells(C5, E5, G5, C6, seconds = 0.4f, apart = 0.075f)
        GameSoundDomain.ROAR -> listOf(
            SoundNote(
                wave = SoundWave.BUZZ,
                from = 150f,
                to = 84f,
                seconds = 0.6f,
                loudness = 0.42f,
                rise = 0.09f,
                wobble = 0.09f,
            ),
            hiss(from = 600f, seconds = 0.5f, loud = 0.25f, rise = 0.1f),
        )
        GameSoundDomain.MEOW -> listOf(
            reedy(from = 520f, to = 830f, seconds = 0.17f, loud = 0.3f, rise = 0.05f),
            reedy(
                from = 820f,
                to = 470f,
                seconds = 0.32f,
                start = 0.13f,
                loud = 0.3f,
                rise = 0.03f,
            ),
        )
        GameSoundDomain.WIN ->
            bells(C5, E5, G5, C6, G5, C6, E6, seconds = 0.5f, apart = 0.11f)
        GameSoundDomain.LOSE -> listOf(
            reedy(from = 392f, seconds = 0.24f, loud = 0.26f),
            reedy(from = 330f, seconds = 0.24f, start = 0.2f, loud = 0.26f),
            reedy(from = 262f, to = 220f, seconds = 0.6f, start = 0.4f, loud = 0.28f),
        )
    }

private fun round(from: Float, to: Float = from, seconds: Float, start: Float = 0f, loud: Float) =
    SoundNote(
        wave = SoundWave.ROUND,
        from = from,
        to = to,
        seconds = seconds,
        start = start,
        loudness = loud,
    )

private fun reedy(
    from: Float,
    to: Float = from,
    seconds: Float,
    start: Float = 0f,
    loud: Float,
    rise: Float = 0.01f,
) = SoundNote(
    wave = SoundWave.REEDY,
    from = from,
    to = to,
    seconds = seconds,
    start = start,
    loudness = loud,
    rise = rise,
)

private fun hiss(
    from: Float,
    to: Float = from,
    seconds: Float,
    loud: Float,
    rise: Float = 0.002f,
) = SoundNote(
    wave = SoundWave.HISS,
    from = from,
    to = to,
    seconds = seconds,
    loudness = loud,
    rise = rise,
)

// A bell is its note with a quiet one high above it that is gone sooner.
private fun bells(vararg pitches: Float, seconds: Float, apart: Float, loud: Float = 0.32f) =
    pitches.flatMapIndexed { index, pitch ->
        listOf(
            round(from = pitch, seconds = seconds, start = index * apart, loud = loud),
            round(
                from = pitch * 3,
                seconds = seconds / 3,
                start = index * apart,
                loud = loud * 0.25f,
            ),
        )
    }
