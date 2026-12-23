package com.eyther.lumbridge.games.upstairs.domain.model

/** Something the house gives up for good once its goal is met. It is a hero or a keepsake. */
enum class UnlockDomain(
    val hero: HeroDomain? = null,
    val keepsake: KeepsakeDomain? = null,
) {
    PIP(hero = HeroDomain.PIP),
    WICK(hero = HeroDomain.WICK),
    BRAM(hero = HeroDomain.BRAM),
    PAPER_CLIP(keepsake = KeepsakeDomain.PAPER_CLIP),
    MUSIC_BOX(keepsake = KeepsakeDomain.MUSIC_BOX),
    RUBBER_BAND(keepsake = KeepsakeDomain.RUBBER_BAND),
    SOMEBODYS_TOOTH(keepsake = KeepsakeDomain.SOMEBODYS_TOOTH),
}
