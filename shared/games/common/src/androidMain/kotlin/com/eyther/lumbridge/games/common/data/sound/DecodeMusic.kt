package com.eyther.lumbridge.games.common.data.sound

import android.media.MediaCodec
import android.media.MediaDataSource
import android.media.MediaExtractor
import android.media.MediaFormat
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.nio.ByteBuffer
import java.nio.ByteOrder

private const val WAITS_MICROS = 10_000L
private const val SAMPLE_BYTES = 2

/** Every sample of a file of music with one channel. */
internal fun decodeMusic(m4a: ByteArray): ShortArray {
    val extractor = MediaExtractor()
    try {
        extractor.setDataSource(BytesSource(m4a))
        val format = extractor.getTrackFormat(0)
        extractor.selectTrack(0)
        val codec = MediaCodec.createDecoderByType(
            format.getString(MediaFormat.KEY_MIME) ?: throw IOException("Not a file of music"),
        )
        try {
            codec.configure(format, null, null, 0)
            codec.start()
            return codec.decode(extractor)
        } catch (error: IllegalStateException) {
            throw IOException(error)
        } finally {
            codec.release()
        }
    } finally {
        extractor.release()
    }
}

private fun MediaCodec.decode(extractor: MediaExtractor): ShortArray {
    val decoded = ByteArrayOutputStream()
    val info = MediaCodec.BufferInfo()
    var isRead = false
    while (info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM == 0) {
        if (!isRead) isRead = readInto(extractor)
        val index = dequeueOutputBuffer(info, WAITS_MICROS)
        if (index < 0) continue
        getOutputBuffer(index)?.let { buffer -> decoded.write(buffer.bytes(info)) }
        releaseOutputBuffer(index, false)
    }
    val bytes = decoded.toByteArray()
    val samples = ShortArray(bytes.size / SAMPLE_BYTES)
    ByteBuffer.wrap(bytes).order(ByteOrder.nativeOrder()).asShortBuffer().get(samples)
    return samples
}

/** @return whether that was the last of it. */
private fun MediaCodec.readInto(extractor: MediaExtractor): Boolean {
    val index = dequeueInputBuffer(WAITS_MICROS)
    if (index < 0) return false
    val buffer = getInputBuffer(index) ?: return false
    val size = extractor.readSampleData(buffer, 0)
    if (size < 0) {
        queueInputBuffer(index, 0, 0, 0, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
        return true
    }
    queueInputBuffer(index, 0, size, extractor.sampleTime, 0)
    extractor.advance()
    return false
}

private fun ByteBuffer.bytes(info: MediaCodec.BufferInfo): ByteArray {
    position(info.offset)
    return ByteArray(info.size).also { get(it) }
}

private class BytesSource(private val bytes: ByteArray) : MediaDataSource() {
    override fun readAt(position: Long, buffer: ByteArray, offset: Int, size: Int): Int {
        if (position >= bytes.size) return -1
        val count = minOf(size, bytes.size - position.toInt())
        bytes.copyInto(
            destination = buffer,
            destinationOffset = offset,
            startIndex = position.toInt(),
            endIndex = position.toInt() + count,
        )
        return count
    }

    override fun getSize(): Long = bytes.size.toLong()

    override fun close() = Unit
}
