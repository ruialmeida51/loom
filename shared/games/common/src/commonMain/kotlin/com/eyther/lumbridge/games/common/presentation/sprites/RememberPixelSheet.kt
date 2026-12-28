package com.eyther.lumbridge.games.common.presentation.sprites

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.produceState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

private val sheets = mutableMapOf<String, PixelSheet>()
private val sheetsMutex = Mutex()

/**
 * A sheet of pixel drawings. Null while it loads.
 *
 * @param file names it without its ending, for [read] to read from the game's own resources.
 */
@Composable
fun rememberPixelSheet(
    file: String,
    read: suspend (file: String) -> ByteArray,
): PixelSheet? = key(file) {
    // With another file this starts over, so nobody gets the drawings of the last one.
    val sheet by produceState(initialValue = sheets[file]) {
        value = withContext(Dispatchers.Default) { sheet(file = file, read = read) }
    }
    sheet
}

// Read once and kept, so coming back to a game draws straight away.
private suspend fun sheet(
    file: String,
    read: suspend (file: String) -> ByteArray,
): PixelSheet = sheetsMutex.withLock {
    sheets.getOrPut(file) {
        PixelSheetReader.read(
            picture = read("$file.png"),
            text = read("$file.txt").decodeToString(),
        )
    }
}
