package com.eyther.lumbridge.tools.detekt

import dev.detekt.api.Config
import dev.detekt.api.Entity
import dev.detekt.api.Finding
import dev.detekt.api.Rule
import org.jetbrains.kotlin.psi.KtCallExpression
import org.jetbrains.kotlin.psi.KtClassOrObject

/**
 * A wire timestamp becomes an `Instant` in its data mapper, inside the DataSource's error handling,
 * so domain and presentation never parse one. `parseOrNull` is allowed: it cannot throw.
 */
class NoInstantParse(config: Config) : Rule(
    config,
    "Parse timestamps in the data mapper, not in domain or presentation.",
) {

    override fun visitCallExpression(expression: KtCallExpression) {
        super.visitCallExpression(expression)

        val isInMapper = expression.packageName().contains(".data.")
        val parsesInstant = expression.calleeName() == "parse" &&
            expression.receiverText() == "Instant"

        if (parsesInstant && !isInMapper) {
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
