package com.eyther.lumbridge.games.buttonbox.presentation.text

import androidx.compose.runtime.Composable
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxBossDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxGoalDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxThemeDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.ButtonKindDomain
import com.eyther.lumbridge.games.buttonbox.generated.resources.Res
import com.eyther.lumbridge.games.buttonbox.generated.resources.arcade_coral
import com.eyther.lumbridge.games.buttonbox.generated.resources.arcade_cream
import com.eyther.lumbridge.games.buttonbox.generated.resources.arcade_leaf
import com.eyther.lumbridge.games.buttonbox.generated.resources.arcade_mustard
import com.eyther.lumbridge.games.buttonbox.generated.resources.arcade_plum
import com.eyther.lumbridge.games.buttonbox.generated.resources.arcade_sky
import com.eyther.lumbridge.games.buttonbox.generated.resources.boo_coral
import com.eyther.lumbridge.games.buttonbox.generated.resources.boo_cream
import com.eyther.lumbridge.games.buttonbox.generated.resources.boo_leaf
import com.eyther.lumbridge.games.buttonbox.generated.resources.boo_mustard
import com.eyther.lumbridge.games.buttonbox.generated.resources.boo_plum
import com.eyther.lumbridge.games.buttonbox.generated.resources.boo_sky
import com.eyther.lumbridge.games.buttonbox.generated.resources.goal_collect
import com.eyther.lumbridge.games.buttonbox.generated.resources.goal_giant_knot
import com.eyther.lumbridge.games.buttonbox.generated.resources.goal_keys
import com.eyther.lumbridge.games.buttonbox.generated.resources.goal_moth_queen
import com.eyther.lumbridge.games.buttonbox.generated.resources.goal_moths
import com.eyther.lumbridge.games.buttonbox.generated.resources.goal_tins
import com.eyther.lumbridge.games.buttonbox.generated.resources.goal_unpick
import com.eyther.lumbridge.games.buttonbox.generated.resources.goal_untie
import com.eyther.lumbridge.games.buttonbox.generated.resources.kind_coral
import com.eyther.lumbridge.games.buttonbox.generated.resources.kind_cream
import com.eyther.lumbridge.games.buttonbox.generated.resources.kind_leaf
import com.eyther.lumbridge.games.buttonbox.generated.resources.kind_mustard
import com.eyther.lumbridge.games.buttonbox.generated.resources.kind_plum
import com.eyther.lumbridge.games.buttonbox.generated.resources.kind_sky
import com.eyther.lumbridge.games.buttonbox.generated.resources.odd_coral
import com.eyther.lumbridge.games.buttonbox.generated.resources.odd_cream
import com.eyther.lumbridge.games.buttonbox.generated.resources.odd_leaf
import com.eyther.lumbridge.games.buttonbox.generated.resources.odd_mustard
import com.eyther.lumbridge.games.buttonbox.generated.resources.odd_plum
import com.eyther.lumbridge.games.buttonbox.generated.resources.odd_sky
import com.eyther.lumbridge.games.buttonbox.generated.resources.zoo_coral
import com.eyther.lumbridge.games.buttonbox.generated.resources.zoo_cream
import com.eyther.lumbridge.games.buttonbox.generated.resources.zoo_leaf
import com.eyther.lumbridge.games.buttonbox.generated.resources.zoo_mustard
import com.eyther.lumbridge.games.buttonbox.generated.resources.zoo_plum
import com.eyther.lumbridge.games.buttonbox.generated.resources.zoo_sky
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun BoxGoalDomain.text(left: Int, theme: BoxThemeDomain): String = when (this) {
    is BoxGoalDomain.Collect ->
        stringResource(Res.string.goal_collect, left, stringResource(kind.nameText(theme)))
    is BoxGoalDomain.Unpick -> pluralStringResource(Res.plurals.goal_unpick, left, left)
    is BoxGoalDomain.Untie -> pluralStringResource(Res.plurals.goal_untie, left, left)
    is BoxGoalDomain.OpenTins -> pluralStringResource(Res.plurals.goal_tins, left, left)
    is BoxGoalDomain.BringDown -> pluralStringResource(Res.plurals.goal_keys, left, left)
    is BoxGoalDomain.CatchMoths -> pluralStringResource(Res.plurals.goal_moths, left, left)
    is BoxGoalDomain.Beat -> when (boss) {
        BoxBossDomain.GIANT_KNOT -> pluralStringResource(Res.plurals.goal_giant_knot, left, left)
        BoxBossDomain.MOTH_QUEEN -> pluralStringResource(Res.plurals.goal_moth_queen, left, left)
    }
}

private fun ButtonKindDomain.nameText(theme: BoxThemeDomain): StringResource = when (theme) {
    BoxThemeDomain.SEWING -> sewingText
    BoxThemeDomain.BOO -> booText
    BoxThemeDomain.ZOO -> zooText
    BoxThemeDomain.ARCADE -> arcadeText
    BoxThemeDomain.UNEXPLAINED -> unexplainedText
}

private val ButtonKindDomain.sewingText: StringResource
    get() = when (this) {
        ButtonKindDomain.CORAL -> Res.string.kind_coral
        ButtonKindDomain.MUSTARD -> Res.string.kind_mustard
        ButtonKindDomain.SKY -> Res.string.kind_sky
        ButtonKindDomain.LEAF -> Res.string.kind_leaf
        ButtonKindDomain.PLUM -> Res.string.kind_plum
        ButtonKindDomain.CREAM -> Res.string.kind_cream
    }

private val ButtonKindDomain.booText: StringResource
    get() = when (this) {
        ButtonKindDomain.CORAL -> Res.string.boo_coral
        ButtonKindDomain.MUSTARD -> Res.string.boo_mustard
        ButtonKindDomain.SKY -> Res.string.boo_sky
        ButtonKindDomain.LEAF -> Res.string.boo_leaf
        ButtonKindDomain.PLUM -> Res.string.boo_plum
        ButtonKindDomain.CREAM -> Res.string.boo_cream
    }

private val ButtonKindDomain.zooText: StringResource
    get() = when (this) {
        ButtonKindDomain.CORAL -> Res.string.zoo_coral
        ButtonKindDomain.MUSTARD -> Res.string.zoo_mustard
        ButtonKindDomain.SKY -> Res.string.zoo_sky
        ButtonKindDomain.LEAF -> Res.string.zoo_leaf
        ButtonKindDomain.PLUM -> Res.string.zoo_plum
        ButtonKindDomain.CREAM -> Res.string.zoo_cream
    }

private val ButtonKindDomain.arcadeText: StringResource
    get() = when (this) {
        ButtonKindDomain.CORAL -> Res.string.arcade_coral
        ButtonKindDomain.MUSTARD -> Res.string.arcade_mustard
        ButtonKindDomain.SKY -> Res.string.arcade_sky
        ButtonKindDomain.LEAF -> Res.string.arcade_leaf
        ButtonKindDomain.PLUM -> Res.string.arcade_plum
        ButtonKindDomain.CREAM -> Res.string.arcade_cream
    }

private val ButtonKindDomain.unexplainedText: StringResource
    get() = when (this) {
        ButtonKindDomain.CORAL -> Res.string.odd_coral
        ButtonKindDomain.MUSTARD -> Res.string.odd_mustard
        ButtonKindDomain.SKY -> Res.string.odd_sky
        ButtonKindDomain.LEAF -> Res.string.odd_leaf
        ButtonKindDomain.PLUM -> Res.string.odd_plum
        ButtonKindDomain.CREAM -> Res.string.odd_cream
    }
