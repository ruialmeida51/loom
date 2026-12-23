package com.eyther.lumbridge.games.quietcolours.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntSize
import com.eyther.lumbridge.core.presentation.extensions.shimmer
import com.eyther.lumbridge.games.quietcolours.domain.model.PaintingDomain
import com.eyther.lumbridge.games.quietcolours.domain.model.PictureDomain
import com.eyther.lumbridge.games.quietcolours.presentation.drawing.PicturePainter
import com.eyther.lumbridge.games.quietcolours.presentation.drawing.PictureSheet
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** The middle of a picture as far as it has been coloured, as wide as the space it is given. */
@Composable
internal fun PictureThumbnail(painting: PaintingDomain, modifier: Modifier = Modifier) {
    val density = LocalDensity.current.density
    var size by remember { mutableStateOf(IntSize.Zero) }
    var image by remember(painting.picture.id) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(painting, size) {
        if (size == IntSize.Zero) return@LaunchedEffect
        image = withContext(Dispatchers.Default) {
            painting.drawnAt(width = size.width, density = density)
        }
    }
    Box(
        modifier = modifier
            .clipToBounds()
            .onSizeChanged { newSize -> size = newSize }
            .shimmer(shouldShimmer = image == null, shape = RectangleShape),
        contentAlignment = Alignment.Center,
    ) {
        image?.let { drawn ->
            Canvas(Modifier.fillMaxSize()) {
                drawImage(
                    image = drawn,
                    topLeft = Offset(x = 0f, y = (this.size.height - drawn.height) / 2),
                )
            }
        }
    }
}

private fun PaintingDomain.drawnAt(width: Int, density: Float): ImageBitmap {
    val scale = width.toFloat() / PictureDomain.WIDTH
    val image = ImageBitmap(width = width, height = (PictureDomain.HEIGHT * scale).toInt())
    val done = BooleanArray(picture.pieces.size)
    painted.forEach { done[it] = true }
    val canvas = Canvas(image).apply { scale(scale, scale) }
    PicturePainter(sheet = PictureSheet(this), density = density)
        .draw(canvas = canvas, painted = done, chosen = null, scale = scale)

    return image
}
