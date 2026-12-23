package com.eyther.lumbridge.tools.detekt

import org.jetbrains.kotlin.psi.KtCallExpression
import org.jetbrains.kotlin.psi.KtDotQualifiedExpression
import org.jetbrains.kotlin.psi.KtElement
import org.jetbrains.kotlin.psi.KtFunctionLiteral

/** The name the call is made by: `update` for `mutableState.update { }`. */
internal fun KtCallExpression.calleeName(): String? = calleeExpression?.text

/** The receiver's text when the call is qualified: `mutableState` in `mutableState.update {}`. */
internal fun KtCallExpression.receiverText(): String? = when (val parent = parent) {
    is KtDotQualifiedExpression -> parent.receiverExpression.text
    else -> null
}

/** The trailing lambda of a `MutableStateFlow.update { }` call, or null for any other call. */
internal fun KtCallExpression.stateUpdateLambda(): KtFunctionLiteral? {
    val receiver = receiverText()

    return when {
        calleeName() != "update" -> null
        receiver == null -> null
        !receiver.endsWith("state", ignoreCase = true) -> null
        else -> lambdaArguments.firstOrNull()?.getLambdaExpression()?.functionLiteral
    }
}

/** The lambda of `update { }` or of `updateState { }`, which reduces a stream into state. */
internal fun KtCallExpression.stateWriteLambda(): KtFunctionLiteral? = when (calleeName()) {
    "updateState" -> lambdaArguments.firstOrNull()?.getLambdaExpression()?.functionLiteral
    else -> stateUpdateLambda()
}

/** The package of the file the element sits in. */
internal fun KtElement.packageName(): String = containingKtFile.packageFqName.asString()
