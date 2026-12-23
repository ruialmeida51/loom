package com.eyther.lumbridge.core.presentation.resources

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import org.jetbrains.compose.resources.PluralStringResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@Stable
sealed interface TextResource {

    @Composable
    fun getString(): String

    @Stable
    data class Resource(
        val res: StringResource,
        val args: List<Any> = emptyList(),
    ) : TextResource {

        @Composable
        override fun getString(): String = stringResource(res, *args.toTypedArray())
    }

    @Stable
    data class Plural(
        val res: PluralStringResource,
        val quantity: Int,
        val args: List<Any> = emptyList(),
    ) : TextResource {

        @Composable
        override fun getString(): String =
            pluralStringResource(res, quantity, *args.toTypedArray())
    }
}
