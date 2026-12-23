package com.eyther.lumbridge.tools.detekt

import com.intellij.psi.util.PsiTreeUtil
import dev.detekt.api.Config
import dev.detekt.api.Entity
import dev.detekt.api.Finding
import dev.detekt.api.Rule
import org.jetbrains.kotlin.lexer.KtTokens
import org.jetbrains.kotlin.psi.KtCallExpression
import org.jetbrains.kotlin.psi.KtClass
import org.jetbrains.kotlin.psi.KtNameReferenceExpression
import org.jetbrains.kotlin.psi.KtNamedFunction
import org.jetbrains.kotlin.psi.KtParameter
import org.jetbrains.kotlin.psi.KtStringTemplateExpression
import org.jetbrains.kotlin.psi.psiUtil.containingClass

/** A ViewModel event starts by saying that it happened, before any early return. */
class HandlerOpensWithLog(config: Config) : Rule(
    config,
    "Start each on… handler with logManager.debug(TAG, \"📝 onName()\").",
) {

    override fun visitNamedFunction(function: KtNamedFunction) {
        super.visitNamedFunction(function)

        if (function.isHandler() && !function.opensWithItsLog()) {
            report(Finding(Entity.atName(function), description))
        }
    }

    private fun KtNamedFunction.isHandler(): Boolean =
        hasModifier(KtTokens.OVERRIDE_KEYWORD) &&
            HANDLER_NAME.matches(name.orEmpty()) &&
            containingClass()?.name.orEmpty().endsWith("ViewModel")

    private fun KtNamedFunction.opensWithItsLog(): Boolean {
        val first = bodyBlockExpression?.statements?.firstOrNull()?.text.orEmpty()

        return first.startsWith("logManager.debug(TAG, \"📝 $name(")
    }

    private companion object {
        val HANDLER_NAME = Regex("on[A-Z].*")
    }
}

/** 📝 opens a debug line and 💥 an error line, so both are easy to find in a busy console. */
class LogEmoji(config: Config) : Rule(
    config,
    "Open debug lines with 📝 and error lines with 💥.",
) {

    override fun visitCallExpression(expression: KtCallExpression) {
        super.visitCallExpression(expression)

        val emoji = when {
            expression.receiverText() != "logManager" -> return
            expression.calleeName() == "debug" -> "📝 "
            expression.calleeName() == "error" -> "💥 "
            else -> return
        }
        val message = expression.valueArguments.getOrNull(1)?.text.orEmpty()

        if (!message.startsWith("\"$emoji")) {
            report(Finding(Entity.from(expression), description))
        }
    }
}

/** Text a ViewModel receives is what someone typed. Only its ids may reach a log line. */
class NoTypedTextInLog(config: Config) : Rule(
    config,
    "Leave this out of the log: it can be something a person typed. Log ids instead.",
) {

    override fun visitCallExpression(expression: KtCallExpression) {
        super.visitCallExpression(expression)

        val owner = PsiTreeUtil.getParentOfType(expression, KtClass::class.java)?.name.orEmpty()
        if (expression.receiverText() != "logManager" || !owner.endsWith("ViewModel")) return

        val function = PsiTreeUtil.getParentOfType(expression, KtNamedFunction::class.java)
        val typed = function?.valueParameters.orEmpty().filter { it.isTypedText() }.map { it.name }
        val templates = PsiTreeUtil.collectElementsOfType(
            expression,
            KtStringTemplateExpression::class.java,
        )
        val names = templates.flatMap { template ->
            PsiTreeUtil.collectElementsOfType(template, KtNameReferenceExpression::class.java)
        }

        names.filter { name -> name.getReferencedName() in typed }.forEach { name ->
            report(Finding(Entity.from(name), description))
        }
    }

    private fun KtParameter.isTypedText(): Boolean {
        val isText = typeReference?.text?.removeSuffix("?") == "String"
        val isId = name == "id" || name.orEmpty().endsWith("Id")

        return isText && !isId
    }
}
