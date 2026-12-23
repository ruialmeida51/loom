package com.eyther.lumbridge.core.presentation.components.drawing

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.eyther.lumbridge.core.generated.resources.Res
import com.eyther.lumbridge.core.generated.resources.drawing_basket
import com.eyther.lumbridge.core.generated.resources.drawing_gift
import com.eyther.lumbridge.core.generated.resources.drawing_guard
import com.eyther.lumbridge.core.generated.resources.drawing_house
import com.eyther.lumbridge.core.generated.resources.drawing_jar
import com.eyther.lumbridge.core.generated.resources.drawing_notepad
import com.eyther.lumbridge.core.generated.resources.drawing_piggy
import com.eyther.lumbridge.core.generated.resources.drawing_plant
import com.eyther.lumbridge.core.generated.resources.drawing_pot
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

/** Loom's own small pictures. They keep their colours in light and dark. */
enum class LoomDrawing(internal val resource: DrawableResource) {
    BASKET(Res.drawable.drawing_basket),
    HOUSE(Res.drawable.drawing_house),
    PIGGY(Res.drawable.drawing_piggy),
    PLANT(Res.drawable.drawing_plant),
    POT(Res.drawable.drawing_pot),
    JAR(Res.drawable.drawing_jar),
    GIFT(Res.drawable.drawing_gift),
    NOTEPAD(Res.drawable.drawing_notepad),
    GUARD(Res.drawable.drawing_guard),
}

/** A picture that decorates the words beside it, so screen readers skip it. */
@Composable
fun Drawing(drawing: LoomDrawing, modifier: Modifier = Modifier) {
    Image(
        modifier = modifier,
        painter = painterResource(drawing.resource),
        contentDescription = null,
    )
}
