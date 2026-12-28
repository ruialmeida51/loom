package com.eyther.lumbridge.games.common.data.sound

import com.eyther.lumbridge.games.common.domain.sound.GameMusicDomain
import com.eyther.lumbridge.games.common.domain.sound.GameSoundDomain
import com.eyther.lumbridge.games.common.domain.sound.SoundScale
import com.eyther.lumbridge.games.common.generated.resources.Res
import kotlin.math.abs
import kotlin.math.sqrt
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest

private const val PER_SECOND = 22_050
private const val PER_SECOND_AT = 24
private const val CHANNELS_AT = 22

// In the part of an m4a file that says how long it is.
private const val MUSIC_PER_SECOND_AT = 16
private const val MUSIC_LENGTH_AT = 20

class GameFilesTest {

    @Test
    fun everySoundIsThereAndNoneIsLouderThanTheOthers() = runTest {
        for (sound in GameSoundDomain.entries) {
            val file = Res.readBytes("files/sounds/${sound.name.lowercase()}.wav")
            val samples = wavSamples(file)
            val loudest = samples.maxOf { abs(it.toInt()) }

            assertEquals(expected = 1, actual = file[CHANNELS_AT].toInt(), "$sound")
            assertEquals(PER_SECOND, file.number(at = PER_SECOND_AT), "$sound")
            assertTrue(loudness(samples) in 2_500.0..5_700.0, "$sound is ${loudness(samples)}")
            assertTrue(loudest < Short.MAX_VALUE, "$sound is cut off")
            assertTrue(abs(samples.last().toInt()) < 300, "$sound clicks at its end")
            assertTrue(samples.size in PER_SECOND / 40..PER_SECOND * 6, "$sound is too long")
        }
    }

    @Test
    fun everyTuneIsAFileThatPhonesCanPlay() = runTest {
        for (music in GameMusicDomain.entries) {
            val file = Res.readBytes("files/music/${music.name.lowercase()}.m4a")

            assertEquals("ftypM4A ", file.decodeToString(startIndex = 4, endIndex = 12), "$music")
            assertTrue(file.size in 100_000..1_000_000, "$music takes ${file.size} bytes")
        }
    }

    // A loop of the wrong length has a seam, so the file and the number go together.
    @Test
    fun everyTuneHoldsHalfASecondMoreThanItsLoop() = runTest {
        for (music in GameMusicDomain.entries) {
            val file = Res.readBytes("files/music/${music.name.lowercase()}.m4a")
            val header = file.indexOf(word = "mdhd")
            val extra = file.bigNumber(at = header + MUSIC_LENGTH_AT) - MusicLoop.lengthOf(music)

            assertEquals(MusicLoop.PER_SECOND, file.bigNumber(at = header + MUSIC_PER_SECOND_AT), "$music")
            assertTrue(extra in MusicLoop.PER_SECOND / 2..MusicLoop.PER_SECOND, "$music: $extra")
        }
    }

    @Test
    fun climbingRaisesASoundAndEndsAtTheTop() = runTest {
        val chime = wavSamples(Res.readBytes("files/sounds/chime.wav"))

        assertContentEquals(chime, SoundScale.raise(samples = chime, step = 0))
        // The sixth step is an octave up, which is over in half the time.
        assertEquals(chime.size / 2, SoundScale.raise(samples = chime, step = 5).size)
        assertContentEquals(
            SoundScale.raise(samples = chime, step = SoundScale.steps - 1),
            SoundScale.raise(samples = chime, step = 40),
        )
    }

    @Test
    fun samplesComeBackFromTheirFile() {
        val samples = shortArrayOf(1, -2, 300, Short.MIN_VALUE, Short.MAX_VALUE)

        assertContentEquals(samples, wavSamples(wavFile(samples, perSecond = PER_SECOND)))
    }

    // The loudest twentieth of a second.
    private fun loudness(samples: ShortArray): Double =
        samples.toList()
            .chunked(PER_SECOND / 20)
            .maxOf { moment -> sqrt(moment.sumOf { it.toDouble() * it } / moment.size) }

    private fun ByteArray.number(at: Int): Int =
        (0 until 4).sumOf { index -> (this[at + index].toInt() and 0xff) shl (index * 8) }

    private fun ByteArray.indexOf(word: String): Int =
        indices.first { at -> word.indices.all { this[at + it] == word[it].code.toByte() } }

    private fun ByteArray.bigNumber(at: Int): Int =
        (0..3).fold(0) { number, index -> number shl 8 or (this[at + index].toInt() and 0xFF) }
}
