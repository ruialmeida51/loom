package com.eyther.lumbridge.tools.detekt

import com.intellij.psi.PsiComment
import com.intellij.psi.util.PsiTreeUtil
import dev.detekt.api.Config
import dev.detekt.api.Entity
import dev.detekt.api.Finding
import dev.detekt.api.Rule
import org.jetbrains.kotlin.lexer.KtTokens
import org.jetbrains.kotlin.psi.KtFile
import org.jetbrains.kotlin.psi.KtNamedDeclaration
import org.jetbrains.kotlin.psi.KtParameter
import org.jetbrains.kotlin.psi.KtProperty

/** Comments are written without em dashes. */
class NoEmDashInComment(config: Config) : Rule(
    config,
    "Write the comment without an em dash: a comma, colon or full stop.",
) {

    override fun visitKtFile(file: KtFile) {
        super.visitKtFile(file)

        PsiTreeUtil.collectElementsOfType(file, PsiComment::class.java)
            .filter { comment -> comment.text.contains('—') }
            .forEach { comment -> report(Finding(Entity.from(comment), description)) }
    }
}

/** A why inside a body is a short `//` line, never a `/* … */` block. */
class NoBlockComment(config: Config) : Rule(
    config,
    "Use a short // line or the header KDoc instead of a /* */ block.",
) {

    override fun visitKtFile(file: KtFile) {
        super.visitKtFile(file)

        PsiTreeUtil.collectElementsOfType(file, PsiComment::class.java)
            .filter { comment -> comment.tokenType == KtTokens.BLOCK_COMMENT }
            .forEach { comment -> report(Finding(Entity.from(comment), description)) }
    }
}

/** KDoc goes on types and functions; a property is described with `@param` on its class. */
class NoKDocOnProperty(config: Config) : Rule(
    config,
    "Move the KDoc to the owning class as @param, or to a // line on a derived val.",
) {

    override fun visitProperty(property: KtProperty) {
        super.visitProperty(property)

        reportDocumented(property)
    }

    override fun visitParameter(parameter: KtParameter) {
        super.visitParameter(parameter)

        if (parameter.hasValOrVar()) {
            reportDocumented(parameter)
        }
    }

    private fun reportDocumented(declaration: KtNamedDeclaration) {
        if (declaration.docComment != null) {
            report(Finding(Entity.atName(declaration), description))
        }
    }
}
