package com.eyther.lumbridge.games.sockmatch.presentation.text

import com.eyther.lumbridge.games.sockmatch.domain.model.RareSockDomain
import com.eyther.lumbridge.games.sockmatch.generated.resources.Res
import com.eyther.lumbridge.games.sockmatch.generated.resources.rare_bee
import com.eyther.lumbridge.games.sockmatch.generated.resources.rare_bee_story
import com.eyther.lumbridge.games.sockmatch.generated.resources.rare_cactus
import com.eyther.lumbridge.games.sockmatch.generated.resources.rare_cactus_story
import com.eyther.lumbridge.games.sockmatch.generated.resources.rare_disco
import com.eyther.lumbridge.games.sockmatch.generated.resources.rare_disco_story
import com.eyther.lumbridge.games.sockmatch.generated.resources.rare_galaxy
import com.eyther.lumbridge.games.sockmatch.generated.resources.rare_galaxy_story
import com.eyther.lumbridge.games.sockmatch.generated.resources.rare_grandpa
import com.eyther.lumbridge.games.sockmatch.generated.resources.rare_grandpa_story
import com.eyther.lumbridge.games.sockmatch.generated.resources.rare_knight
import com.eyther.lumbridge.games.sockmatch.generated.resources.rare_knight_story
import com.eyther.lumbridge.games.sockmatch.generated.resources.rare_lava
import com.eyther.lumbridge.games.sockmatch.generated.resources.rare_lava_story
import com.eyther.lumbridge.games.sockmatch.generated.resources.rare_mermaid
import com.eyther.lumbridge.games.sockmatch.generated.resources.rare_mermaid_story
import com.eyther.lumbridge.games.sockmatch.generated.resources.rare_mummy
import com.eyther.lumbridge.games.sockmatch.generated.resources.rare_mummy_story
import com.eyther.lumbridge.games.sockmatch.generated.resources.rare_royal
import com.eyther.lumbridge.games.sockmatch.generated.resources.rare_royal_story
import com.eyther.lumbridge.games.sockmatch.generated.resources.rare_sushi
import com.eyther.lumbridge.games.sockmatch.generated.resources.rare_sushi_story
import com.eyther.lumbridge.games.sockmatch.generated.resources.rare_tuxedo
import com.eyther.lumbridge.games.sockmatch.generated.resources.rare_tuxedo_story
import org.jetbrains.compose.resources.StringResource

internal val RareSockDomain.nameText: StringResource
    get() = when (this) {
        RareSockDomain.TUXEDO -> Res.string.rare_tuxedo
        RareSockDomain.MUMMY -> Res.string.rare_mummy
        RareSockDomain.MERMAID -> Res.string.rare_mermaid
        RareSockDomain.KNIGHT -> Res.string.rare_knight
        RareSockDomain.GALAXY -> Res.string.rare_galaxy
        RareSockDomain.SUSHI -> Res.string.rare_sushi
        RareSockDomain.DISCO -> Res.string.rare_disco
        RareSockDomain.CACTUS -> Res.string.rare_cactus
        RareSockDomain.LAVA -> Res.string.rare_lava
        RareSockDomain.BEE -> Res.string.rare_bee
        RareSockDomain.ROYAL -> Res.string.rare_royal
        RareSockDomain.GRANDPA -> Res.string.rare_grandpa
    }

internal val RareSockDomain.storyText: StringResource
    get() = when (this) {
        RareSockDomain.TUXEDO -> Res.string.rare_tuxedo_story
        RareSockDomain.MUMMY -> Res.string.rare_mummy_story
        RareSockDomain.MERMAID -> Res.string.rare_mermaid_story
        RareSockDomain.KNIGHT -> Res.string.rare_knight_story
        RareSockDomain.GALAXY -> Res.string.rare_galaxy_story
        RareSockDomain.SUSHI -> Res.string.rare_sushi_story
        RareSockDomain.DISCO -> Res.string.rare_disco_story
        RareSockDomain.CACTUS -> Res.string.rare_cactus_story
        RareSockDomain.LAVA -> Res.string.rare_lava_story
        RareSockDomain.BEE -> Res.string.rare_bee_story
        RareSockDomain.ROYAL -> Res.string.rare_royal_story
        RareSockDomain.GRANDPA -> Res.string.rare_grandpa_story
    }
