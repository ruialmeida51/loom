package com.eyther.lumbridge.tools.detekt

import dev.detekt.api.Config
import dev.detekt.api.Entity
import dev.detekt.api.Finding
import dev.detekt.api.Rule
import org.jetbrains.kotlin.psi.KtCallExpression
import org.jetbrains.kotlin.psi.KtClassOrObject

/** Times come in through `toLocalDateTime()` / `toUtcISOString()`, never a hand-rolled parse. */
class NoInstantParse(config: Config) : Rule(
    config,
    "Use the datetime helpers (toLocalDateTime, toUtcISOString) instead of Instant.parse.",
) {

    override fun visitCallExpression(expression: KtCallExpression) {
        super.visitCallExpression(expression)

        if (expression.calleeName() == "parse" && expression.receiverText() == "Instant") {
            report(Finding(Entity.from(expression), description))
        }
    }
}

/** The DataSource is the abstraction; a Repository would only pass calls through. */
class NoRepository(config: Config) : Rule(
    config,
    "Use a DataSource interface; a UseCase combines DataSources when it needs more than one.",
) {

    override fun visitClassOrObject(classOrObject: KtClassOrObject) {
        super.visitClassOrObject(classOrObject)

        if (classOrObject.name.orEmpty().endsWith("Repository")) {
            report(Finding(Entity.atName(classOrObject), description))
        }
    }
}
