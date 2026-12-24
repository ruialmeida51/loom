package com.eyther.lumbridge.games.common.data.sound

private const val HEADER = 44
private const val FORMAT_LENGTH = 16
private const val PLAIN = 1
private const val ONE_VOICE = 1
private const val BYTES_EACH = 2
private const val BITS_EACH = 16
private const val BYTE = 8

/** The samples as a sound file, which every phone can read. */
internal fun wavFile(samples: ShortArray, perSecond: Int): ByteArray {
    val length = samples.size * BYTES_EACH
    val file = ByteArray(HEADER + length)
    var at = 0
    fun write(value: Int, bytes: Int) = repeat(bytes) { index ->
        file[at++] = (value shr (index * BYTE)).toByte()
    }
    fun write(text: String) = text.forEach { file[at++] = it.code.toByte() }
    write("RIFF")
    write(value = HEADER - 8 + length, bytes = 4)
    write("WAVEfmt ")
    write(value = FORMAT_LENGTH, bytes = 4)
    write(value = PLAIN, bytes = 2)
    write(value = ONE_VOICE, bytes = 2)
    write(value = perSecond, bytes = 4)
    write(value = perSecond * BYTES_EACH, bytes = 4)
    write(value = BYTES_EACH, bytes = 2)
    write(value = BITS_EACH, bytes = 2)
    write("data")
    write(value = length, bytes = 4)
    for (sample in samples) write(value = sample.toInt(), bytes = 2)
    return file
}

/** The samples of one of the sound files that come with the games, which are all alike. */
internal fun wavSamples(file: ByteArray): ShortArray =
    ShortArray((file.size - HEADER) / BYTES_EACH) { index ->
        val at = HEADER + index * BYTES_EACH
        (file[at].toUByte().toInt() or (file[at + 1].toInt() shl BYTE)).toShort()
    }
