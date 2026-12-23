package com.eyther.lumbridge.tools.detekt

import com.intellij.psi.util.PsiTreeUtil
import dev.detekt.api.Config
import dev.detekt.api.Entity
import dev.detekt.api.Finding
import dev.detekt.api.Location
import dev.detekt.api.Rule
import org.jetbrains.kotlin.lexer.KtTokens
import org.jetbrains.kotlin.psi.KtBinaryExpressionWithTypeRHS
import org.jetbrains.kotlin.psi.KtCallExpression
import org.jetbrains.kotlin.psi.KtElement
import org.jetbrains.kotlin.psi.KtFile
import org.jetbrains.kotlin.psi.KtFunctionType
import org.jetbrains.kotlin.psi.KtIfExpression
import org.jetbrains.kotlin.psi.KtNullableType
import org.jetbrains.kotlin.psi.KtParameter
import org.jetbrains.kotlin.psi.KtProperty
import org.jetbrains.kotlin.psi.KtTypeElement
import org.jetbrains.kotlin.psi.KtValueArgument

/** Decisions are branches over a named value, not `takeIf` / `takeUnless` chains. */
class NoTakeIf(config: Config) : Rule(
    config,
    "Write the decision as when/if over a named value instead of takeIf/takeUnless.",
) {

    override fun visitCallExpression(expression: KtCallExpression) {
        super.visitCallExpression(expression)

        if (expression.calleeName() in setOf("takeIf", "takeUnless")) {
            report(Finding(Entity.from(expression), description))
        }
    }
}

/** Control flow is not compressed into `as?` casts; match the type with `when (x) { is … }`. */
class NoSafeCast(config: Config) : Rule(
    config,
    "Match the type with when (value) { is X -> … } instead of as?.",
) {

    override fun visitBinaryWithTypeRHSExpression(expression: KtBinaryExpressionWithTypeRHS) {
        super.visitBinaryWithTypeRHSExpression(expression)

        if (expression.operationReference.getReferencedNameElementType() == KtTokens.AS_SAFE) {
            report(Finding(Entity.from(expression), description))
        }
    }
}

/** A value stays on the line of its `=`; an expression-bodied function is the one exception. */
class NoBreakAfterEquals(config: Config) : Rule(
    config,
    "Keep the value on the line of its =.",
) {

    override fun visitArgument(argument: KtValueArgument) {
        super.visitArgument(argument)

        val equalsToken = argument.equalsToken ?: return
        val value = argument.getArgumentExpression() ?: return

        if (breaksBetween(equalsToken.textRange.endOffset, value.textRange.startOffset, argument)) {
            report(Finding(Entity.from(argument), description))
        }
    }

    override fun visitProperty(property: KtProperty) {
        super.visitProperty(property)

        val equalsToken = property.equalsToken ?: return
        val value = property.initializer ?: return

        if (breaksBetween(equalsToken.textRange.endOffset, value.textRange.startOffset, property)) {
            report(Finding(Entity.from(property), description))
        }
    }

    private fun breaksBetween(
        from: Int,
        to: Int,
        element: KtElement,
    ): Boolean {
        val fileText = element.containingKtFile.text

        return fileText.substring(from, to).contains('\n')
    }
}

/** Two outcomes are an `if`/`else`; three or more are a `when`. */
class NoElseIfChain(config: Config) : Rule(
    config,
    "Three or more branches are a when, not an else-if chain.",
) {

    override fun visitIfExpression(expression: KtIfExpression) {
        super.visitIfExpression(expression)

        // Only an else belongs to the chain above; an if can also be a loop's whole body.
        val parent = expression.parent?.parent
        val isHeadOfChain = parent !is KtIfExpression || parent.`else` != expression

        if (isHeadOfChain && expression.`else` is KtIfExpression) {
            report(Finding(Entity.from(expression), description))
        }
    }
}

/** `modifier =` is the first argument of a composable call. */
class ModifierFirst(config: Config) : Rule(
    config,
    "Put modifier = first in the call.",
) {

    override fun visitCallExpression(expression: KtCallExpression) {
        super.visitCallExpression(expression)

        val names = expression.valueArguments.map { argument ->
            argument.getArgumentName()?.asName?.asString()
        }
        val modifierIndex = names.indexOf("modifier")

        if (modifierIndex > 0) {
            report(Finding(Entity.from(expression), description))
        }
    }
}

/** Function-type parameters name what they carry: `(email: String) -> Unit`. */
class NamedFunctionTypeParameters(config: Config) : Rule(
    config,
    "Name the parameters of a function type: (email: String) -> Unit.",
) {

    override fun visitParameter(parameter: KtParameter) {
        super.visitParameter(parameter)

        val functionType = parameter.typeReference?.typeElement.unwrapNullable() ?: return
        val unnamed = functionType.parameters.any { typeParameter ->
            typeParameter.nameIdentifier == null
        }

        if (unnamed) {
            report(Finding(Entity.from(parameter), description))
        }
    }

    private fun KtTypeElement?.unwrapNullable(): KtFunctionType? = when (this) {
        is KtFunctionType -> this
        is KtNullableType -> innerType.unwrapNullable()
        else -> null
    }
}

/** Lines stay within 100 columns; imports and the package line are exempt. */
class MaxLineLength(config: Config) : Rule(
    config,
    "Keep the line within $MAX_COLUMNS columns.",
) {

    override fun visitKtFile(file: KtFile) {
        super.visitKtFile(file)

        var offset = 0

        file.text.lines().forEach { line ->
            val exempt = line.startsWith("import ") || line.startsWith("package ")

            if (line.length > MAX_COLUMNS && !exempt) {
                val indent = line.length - line.trimStart().length
                val element = file.findElementAt(offset + indent) ?: file
                val owner = PsiTreeUtil.getNonStrictParentOfType(element, KtElement::class.java)
                // Named by its own text, so the finding is the same when lines above it change.
                val entity = Entity(
                    signature = "${file.name}:${line.trim()}",
                    location = Location.from(element),
                    ktElement = owner ?: file,
                )

                report(Finding(entity, description))
            }

            offset += line.length + 1
        }
    }

    private companion object {
        const val MAX_COLUMNS = 100
    }
}
