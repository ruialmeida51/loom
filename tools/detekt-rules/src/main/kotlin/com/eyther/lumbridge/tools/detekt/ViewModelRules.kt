package com.eyther.lumbridge.tools.detekt

import com.intellij.psi.util.PsiTreeUtil
import dev.detekt.api.Config
import dev.detekt.api.Entity
import dev.detekt.api.Finding
import dev.detekt.api.Rule
import org.jetbrains.kotlin.psi.KtCallExpression

/** Handlers launch with `launch { }` from the lifecycle helpers, never `viewModelScope.launch`. */
class NoViewModelScopeLaunch(config: Config) : Rule(
    config,
    "Use launch { } from the viewmodel lifecycle helpers, not viewModelScope.launch.",
) {

    override fun visitCallExpression(expression: KtCallExpression) {
        super.visitCallExpression(expression)

        val isHelper = expression.packageName().endsWith(".viewmodel.lifecycle")
        val launchesOnScope = expression.calleeName() == "launch" &&
            expression.receiverText() == "viewModelScope"

        if (launchesOnScope && !isHelper) {
            report(Finding(Entity.from(expression), description))
        }
    }
}

/** The parameter of a state `update { }` is always named `oldState`. */
class OldStateParameter(config: Config) : Rule(
    config,
    "Name the update { } parameter oldState.",
) {

    override fun visitCallExpression(expression: KtCallExpression) {
        super.visitCallExpression(expression)

        val lambda = expression.stateUpdateLambda() ?: return
        val parameterName = lambda.valueParameters.singleOrNull()?.name

        if (parameterName != "oldState") {
            report(Finding(Entity.from(expression), description))
        }
    }
}

/** A state `update { }` is a pure `(State) -> State`: it re-runs when a write races it. */
class NoSideEffectInUpdate(config: Config) : Rule(
    config,
    "Keep launch, emit and use case calls out of update { }; it re-runs on contention.",
) {

    override fun visitCallExpression(expression: KtCallExpression) {
        super.visitCallExpression(expression)

        val lambda = expression.stateUpdateLambda() ?: return
        val calls = PsiTreeUtil.collectElementsOfType(lambda, KtCallExpression::class.java)
        val sideEffects = calls.filter { call -> call.isSideEffect() }

        sideEffects.forEach { call ->
            report(Finding(Entity.from(call), description))
        }
    }

    private fun KtCallExpression.isSideEffect(): Boolean {
        val receiver = receiverText().orEmpty()

        return when {
            calleeName() in SIDE_EFFECT_CALLS -> true
            receiver.endsWith("UseCase") -> true
            else -> false
        }
    }

    private companion object {
        val SIDE_EFFECT_CALLS = setOf("launch", "emit", "send", "tryEmit")
    }
}

/** A `copy` that writes state puts each field on its own line. */
class ExpandedCopyInUpdate(config: Config) : Rule(
    config,
    "Expand copy( ) inside update { } and updateState { }: one field per line, even for one field.",
) {

    override fun visitCallExpression(expression: KtCallExpression) {
        super.visitCallExpression(expression)

        val lambda = expression.stateWriteLambda() ?: return
        val calls = PsiTreeUtil.collectElementsOfType(lambda, KtCallExpression::class.java)
        val squeezed = calls.filter { call ->
            call.calleeName() == "copy" && !call.hasEachArgumentOnItsOwnLine()
        }

        squeezed.forEach { call ->
            report(Finding(Entity.from(call), description))
        }
    }

    private fun KtCallExpression.hasEachArgumentOnItsOwnLine(): Boolean =
        valueArguments.all { argument ->
            argument.prevSibling?.text.orEmpty().contains('\n')
        }
}
