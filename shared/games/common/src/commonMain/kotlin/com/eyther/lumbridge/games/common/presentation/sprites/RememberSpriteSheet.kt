package com.eyther.lumbridge.games.common.presentation.sprites

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import com.eyther.lumbridge.games.common.generated.resources.Res
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

private const val CAST_FILE = "files/sprites/cast.txt"
private const val GUESTS_FILE = "files/sprites/guests.txt"
private val sheets = mutableMapOf<String, SpriteSheet>()
private val sheetsMutex = Mutex()

/**
 * The drawings of one game together with the cast every game shares. Null while they load.
 *
 * @param file names the game's own sheet, which [read] reads from that game's resources.
 */
@Composable
fun rememberSpriteSheet(
    file: String,
    read: suspend (file: String) -> ByteArray,
): SpriteSheet? {
    val sheet by produceState<SpriteSheet?>(initialValue = null, file) {
        value = withContext(Dispatchers.Default) {
            cast() + sheet(file = file, read = read)
        }
    }
    return sheet
}

/** Only the cast, for a page that shows no game's own drawings. */
@Composable
fun rememberCast(): SpriteSheet? {
    val sheet by produceState<SpriteSheet?>(initialValue = null) {
        value = withContext(Dispatchers.Default) { cast() }
    }
    return sheet
}

// The heroes and their dust, with the ghosts, animals, arcade bits and visitors of every game.
private suspend fun cast(): SpriteSheet {
    val heroes = sheet(file = CAST_FILE, read = Res::readBytes)
    val guests = sheet(file = GUESTS_FILE, read = Res::readBytes)
    return heroes + guests
}

// Read once and kept, so coming back to a game draws straight away.
private suspend fun sheet(
    file: String,
    read: suspend (file: String) -> ByteArray,
): SpriteSheet = sheetsMutex.withLock {
    sheets.getOrPut(file) { SpriteReader.read(read(file).decodeToString()) }
}
