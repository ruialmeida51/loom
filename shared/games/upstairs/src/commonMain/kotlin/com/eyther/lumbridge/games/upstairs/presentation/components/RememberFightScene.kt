package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import com.eyther.lumbridge.games.common.presentation.effects.rememberBoardLetters
import com.eyther.lumbridge.games.common.presentation.sound.LocalGameSounds
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.upstairs.domain.fight.FightFoe
import com.eyther.lumbridge.games.upstairs.domain.fight.StairsFight
import com.eyther.lumbridge.games.upstairs.domain.model.CardDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.FightLineDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HeldCardDomain
import com.eyther.lumbridge.games.upstairs.domain.model.SuitDomain
import com.eyther.lumbridge.games.upstairs.presentation.board.CardDrawing
import com.eyther.lumbridge.games.upstairs.presentation.board.CardWords
import com.eyther.lumbridge.games.upstairs.presentation.board.FightEffects
import com.eyther.lumbridge.games.upstairs.presentation.board.FightScene
import com.eyther.lumbridge.games.upstairs.presentation.board.FightWord
import com.eyther.lumbridge.games.upstairs.presentation.board.FightWords
import com.eyther.lumbridge.games.upstairs.presentation.board.FoeDrawing
import com.eyther.lumbridge.games.upstairs.presentation.board.HeroCorner
import com.eyther.lumbridge.games.upstairs.presentation.board.PlanWord
import com.eyther.lumbridge.games.upstairs.presentation.board.RoomDrawing
import com.eyther.lumbridge.games.upstairs.presentation.text.does
import com.eyther.lumbridge.games.upstairs.presentation.text.name
import com.eyther.lumbridge.games.upstairs.presentation.text.nameText
import com.eyther.lumbridge.games.upstairs.presentation.text.text
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun rememberFightScene(
    climb: ClimbDomain,
    fight: StairsFight,
    sprites: SpriteSheet,
    onPlayed: (seconds: Float) -> Unit,
    onCard: (index: Int, target: FightFoe?) -> Unit,
): FightScene {
    val letters = rememberBoardLetters()
    val sounds = LocalGameSounds.current
    val bodyLetters = rememberBoardLetters(style = MaterialTheme.typography.bodyMedium)
    val currentPlayed by rememberUpdatedState(onPlayed)
    val currentCard by rememberUpdatedState(onCard)
    val words = fightWords()
    return remember(fight, sprites, letters, bodyLetters) {
        FightScene(
            fight = fight,
            room = RoomDrawing(floor = climb.floor, sprites = sprites),
            hero = HeroCorner(
                hero = climb.hero,
                mostLife = climb.mostLife,
                sprites = sprites,
                words = words,
                letters = letters,
            ),
            foes = FoeDrawing(sprites = sprites, words = words, letters = letters),
            cards = CardDrawing(
                sprites = sprites,
                words = words,
                letters = letters,
                bodyLetters = bodyLetters,
            ),
            effects = FightEffects(
                fight = fight,
                words = words,
                letters = letters,
                sounds = sounds,
            ),
            onPlayed = { seconds -> currentPlayed(seconds) },
            onCard = { index, target -> currentCard(index, target) },
        )
    }
}

@Composable
private fun fightWords(): FightWords {
    val everyCard = CardDomain.entries.flatMap { card ->
        listOf(HeldCardDomain(card), HeldCardDomain(card = card, sharp = true))
    }
    return FightWords(
        words = FightWord.entries.associateWith { stringResource(it.text) },
        lines = FightLineDomain.entries.associateWith { stringResource(it.text) },
        suits = SuitDomain.entries.associateWith { stringResource(it.nameText) },
        cards = everyCard.associateWith { CardWords(name = it.name(), does = it.does()) },
        plans = PlanWord.entries.associateWith { stringResource(it.text) },
    )
}
