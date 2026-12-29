package com.eyther.lumbridge.features.receipts.domain.model

private const val ACCENTED = "áàâãäåéèêëíìîïóòôõöúùûüçñ"
private const val PLAIN = "aaaaaaeeeeiiiiooooouuuucn"

/** Small letters without accents: receipts print "PAO" for what a list calls "Pão". */
internal fun String.folded(): String =
    lowercase()
        .map { letter ->
            val index = ACCENTED.indexOf(letter)
            if (index < 0) letter else PLAIN[index]
        }
        .joinToString(separator = "")
