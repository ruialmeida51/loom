package com.eyther.lumbridge.app.demo.data


/** Puts [item] where the one it replaces was, or at the end when it is new. */
internal fun <T> List<T>.replacing(item: T, isOld: (old: T) -> Boolean): List<T> =
    if (any(isOld)) map { if (isOld(it)) item else it } else this + item
