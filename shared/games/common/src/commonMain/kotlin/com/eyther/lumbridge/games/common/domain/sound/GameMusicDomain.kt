package com.eyther.lumbridge.games.common.domain.sound

/** The tunes. Each is a file of the same name in `files/music`, and goes round and round. */
enum class GameMusicDomain(val title: String, val artist: String, val licence: String) {
    CALM(title = "Cozy Puzzle Title", artist = "MintoDog", licence = "CC0"),
    BATTLE(title = "Jazzy Battle Theme", artist = "MintoDog", licence = "CC0"),
    MIDNIGHT(title = "Midnight Cruiser", artist = "Zane Little Music", licence = "CC0"),
    FREEWAY(title = "Freeway Fumes", artist = "Zane Little Music", licence = "CC0"),
    WEDNESDAY(
        title = "Wednesday Night Funk Fusion",
        artist = "Zane Little Music",
        licence = "CC0",
    ),
    OILED(
        title = "Well oiled, shiny Oscillators",
        artist = "Viktor Kraus",
        licence = "CC BY 3.0",
    ),
    URBANIA(title = "Urbania", artist = "Macro", licence = "CC BY 3.0"),
    FUNKED(title = "Funked Up", artist = "Joth", licence = "CC0"),
}
