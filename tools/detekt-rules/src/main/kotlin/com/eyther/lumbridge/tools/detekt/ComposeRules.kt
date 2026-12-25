package com.eyther.lumbridge.tools.detekt

import dev.detekt.api.Config
import dev.detekt.api.Entity
import dev.detekt.api.Finding
import dev.detekt.api.Rule
import org.jetbrains.kotlin.psi.KtCallExpression
import org.jetbrains.kotlin.psi.KtNamedFunction
import org.jetbrains.kotlin.psi.psiUtil.collectDescendantsOfType

private const val CORE_COMPONENTS = "com.eyther.lumbridge.core.presentation.components"
private const val CORE_BOTTOM_SHEET = "$CORE_COMPONENTS.bottomsheet"

/** Content loading uses a skeleton; only core's components draw a spinner (button loading). */
class NoCircularProgressIndicator(config: Config) : Rule(
    config,
    "Use a skeleton for content loading, or a component's loading = true for actions.",
) {

    override fun visitCallExpression(expression: KtCallExpression) {
        super.visitCallExpression(expression)

        val isSpinner = expression.calleeName() == "CircularProgressIndicator"

        if (isSpinner && !expression.packageName().startsWith(CORE_COMPONENTS)) {
            report(Finding(Entity.from(expression), description))
        }
    }
}

/** Sheets go through the bottom sheet pattern, never a bare `ModalBottomSheet`. */
class NoModalBottomSheet(config: Config) : Rule(
    config,
    "Register a bottom sheet with the BottomSheetController instead of ModalBottomSheet.",
) {

    override fun visitCallExpression(expression: KtCallExpression) {
        super.visitCallExpression(expression)

        val isModalSheet = expression.calleeName() == "ModalBottomSheet"

        if (isModalSheet && !expression.packageName().startsWith(CORE_BOTTOM_SHEET)) {
            report(Finding(Entity.from(expression), description))
        }
    }
}

/** `Inner*Screen` takes individual values and lambdas, never a ViewModel or the whole `State`. */
class NoViewModelInInnerScreen(config: Config) : Rule(
    config,
    "Pass individual values and callbacks to Inner*Screen, not a ViewModel or the whole State.",
) {

    override fun visitNamedFunction(function: KtNamedFunction) {
        super.visitNamedFunction(function)

        val isInnerScreen = INNER_SCREEN.matches(function.name.orEmpty())
        // InnerTasksScreen may take a LazyListState, but not its own TasksState.
        val ownState = function.name.orEmpty().removePrefix("Inner").removeSuffix("Screen") + "State"
        val wholeType = function.valueParameters
            .map { parameter -> parameter.typeReference?.text.orEmpty() }
            .firstOrNull { type ->
                type.endsWith("ViewModel") || type.endsWith("Contract") || type == ownState
            }

        if (isInnerScreen && wholeType != null) {
            report(Finding(Entity.atName(function), "Inner*Screen takes $wholeType. $description"))
        }
    }

    private companion object {
        val INNER_SCREEN = Regex("Inner\\w*Screen")
    }
}

/** Shared ViewModels are owned by the Host and passed down, never fetched by a Screen. */
class NoSharedViewModelInScreen(config: Config) : Rule(
    config,
    "Take the shared ViewModel from the Host instead of koinViewModel(viewModelStoreOwner = …).",
) {

    override fun visitCallExpression(expression: KtCallExpression) {
        super.visitCallExpression(expression)

        val namesOwner = expression.valueArguments.any { argument ->
            argument.getArgumentName()?.asName?.asString() == "viewModelStoreOwner"
        }

        val isInScreen = expression.packageName().contains(".presentation.")

        if (expression.calleeName() == "koinViewModel" && namesOwner && isInScreen) {
            report(Finding(Entity.from(expression), description))
        }
    }
}

/** A Host is what moves between pages. One page, or a part of one, is a `Page` or a component. */
class HostOwnsNavigator(config: Config) : Rule(
    config,
    "A Host owns a Navigator. Call one page a Page and a part of one by what it is.",
) {

    override fun visitNamedFunction(function: KtNamedFunction) {
        super.visitNamedFunction(function)

        val isHost = function.name.orEmpty().endsWith("Host") &&
            function.annotationEntries.any { it.shortName?.asString() == "Composable" }
        val ownsNavigator = function
            .collectDescendantsOfType<KtCallExpression>()
            .any { it.calleeName() == "Navigator" }

        if (isHost && !ownsNavigator) {
            report(Finding(Entity.atName(function), description))
        }
    }
}
