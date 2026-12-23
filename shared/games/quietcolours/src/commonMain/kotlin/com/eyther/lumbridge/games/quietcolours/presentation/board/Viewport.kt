package com.eyther.lumbridge.games.quietcolours.presentation.board

/**
 * How the picture sits on the screen, in pixels.
 *
 * @param zoom 1 shows all of the picture.
 * @param x Where its left edge is.
 * @param y Where its top edge is.
 */
internal data class Viewport(val zoom: Float, val x: Float, val y: Float)
