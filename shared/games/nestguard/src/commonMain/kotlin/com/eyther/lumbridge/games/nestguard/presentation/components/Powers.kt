package com.eyther.lumbridge.games.nestguard.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.nestguard.domain.battle.BoardSpot
import com.eyther.lumbridge.games.nestguard.domain.model.PowerDomain
import com.eyther.lumbridge.games.nestguard.presentation.board.NestScene
import com.eyther.lumbridge.games.nestguard.presentation.viewmodel.contracts.NestGlance

/** The powers this level has, dragged over the board that is [boardAt]. */
@Composable
internal fun Powers(
    glance: NestGlance,
    armed: PowerDomain?,
    sprites: SpriteSheet,
    scene: NestScene,
    boardAt: () -> Rect,
    actions: BattleActions,
) {
    for ((power, charge) in glance.charges) {
        var landing by remember(power) { mutableStateOf<BoardSpot?>(null) }
        PowerButton(
            power = power,
            charge = charge,
            armed = armed == power,
            sprites = sprites,
            onTapped = { actions.onPowerTapped(power) },
            onAtFront = {
                actions.onPowerAtFront(power)
                scene.showChange()
            },
            onDragged = { finger ->
                val board = boardAt()
                landing = scene.aim(
                    power = power,
                    part = Offset(
                        x = (finger.x - board.left) / board.width,
                        y = (finger.y - board.top) / board.height,
                    ),
                )
            },
            onDropped = {
                scene.stopAiming()
                landing?.let { at -> actions.onPowerDropped(power, at) }
                landing = null
            },
            onDragStopped = {
                scene.stopAiming()
                landing = null
            },
        )
    }
}
