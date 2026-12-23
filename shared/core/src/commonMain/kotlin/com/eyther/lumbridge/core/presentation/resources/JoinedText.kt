package com.eyther.lumbridge.core.presentation.resources

import androidx.compose.runtime.Composable
import com.eyther.lumbridge.core.generated.resources.Res
import com.eyther.lumbridge.core.generated.resources.joined_and
import org.jetbrains.compose.resources.stringResource

/** "Alex", "Alex and Sam" or "Alex, Sam and Rita". */
@Composable
fun joinedText(parts: List<String>): String =
    if (parts.size < 2) parts.firstOrNull().orEmpty()
    else stringResource(Res.string.joined_and, parts.dropLast(1).joinToString(), parts.last())
