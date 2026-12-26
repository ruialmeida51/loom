package com.eyther.lumbridge.tools.detekt

import dev.detekt.api.RuleSet
import dev.detekt.api.RuleSetId
import dev.detekt.api.RuleSetProvider

/**
 * The house rules from `ai/PATTERNS_BOUNDARIES.md` and `ai/PATTERNS_STYLE.md` that a tool can
 * check, so the audit agents only judge what needs judgement.
 */
class LoomRuleSetProvider : RuleSetProvider {

    override val ruleSetId = RuleSetId("loom")

    override fun instance() = RuleSet(
        id = ruleSetId,
        rules = listOf(
            ::NoViewModelScopeLaunch,
            ::OldStateParameter,
            ::NoSideEffectInUpdate,
            ::ExpandedCopyInUpdate,
            ::NoTakeIf,
            ::NoSafeCast,
            ::NoBreakAfterEquals,
            ::NoElseIfChain,
            ::ModifierFirst,
            ::NamedFunctionTypeParameters,
            ::MaxLineLength,
            ::NoEmDashInComment,
            ::NoBlockComment,
            ::NoKDocOnProperty,
            ::NoCircularProgressIndicator,
            ::NoModalBottomSheet,
            ::NoViewModelInInnerScreen,
            ::NoSharedViewModelInScreen,
            ::HostOwnsNavigator,
            ::NoInstantParse,
            ::NoRepository,
            ::HandlerOpensWithLog,
            ::LogEmoji,
            ::NoTypedTextInLog,
        ),
    )
}
