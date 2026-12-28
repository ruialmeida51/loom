package com.eyther.lumbridge.features.account.presentation.mapper

import androidx.compose.runtime.Composable
import com.eyther.lumbridge.features.account.domain.model.PaymentOptionDomain
import org.jetbrains.compose.resources.stringResource

/** What its owner calls it, or else what kind it is. */
@Composable
fun PaymentOptionDomain.title(): String = name ?: stringResource(kind.label())

/** The number or username, after the kind when the [title] doesn't say it. */
@Composable
fun PaymentOptionDomain.details(): String =
    if (name == null) formatted() else "${stringResource(kind.label())} · ${formatted()}"
