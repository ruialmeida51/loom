package com.eyther.lumbridge.games.catrunner.domain.model

/** A power at work, with [left] of its [lasts] seconds to go. */
data class PowerLeftDomain(val power: PowerDomain, val left: Float, val lasts: Float)
