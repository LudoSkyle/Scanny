package fr.skyle.scanny.ui.core.code.image

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import fr.skyle.scanny.domain.model.CodeShape
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * A logo cut to its [shape]: qrose gives a shape to the blank around a logo only, and draws the logo
 * itself as a rectangle. [cornerRadius] is a fraction of the shorter side, for a rounded logo.
 *
 * The logo takes a square, its image centered in it without being stretched: qrose clears a square of
 * the longer side of a logo, but places it as if it had the height of the logo, so that the blank
 * around a logo wider than high went down under it.
 */
internal class ShapedLogoPainter(
    private val image: ImageBitmap,
    private val shape: CodeShape,
    private val cornerRadius: Float,
) : Painter() {

    override val intrinsicSize: Size = max(image.width, image.height).toFloat().let { side ->
        Size(width = side, height = side)
    }

    override fun DrawScope.onDraw() {
        val scale = min(size.width / image.width, size.height / image.height)
        val imageSize = Size(width = image.width * scale, height = image.height * scale)
        val bounds = Rect(
            offset = Offset(x = (size.width - imageSize.width) / 2, y = (size.height - imageSize.height) / 2),
            size = imageSize,
        )
        val path = Path().apply {
            when (shape) {
                CodeShape.SQUARE -> addRect(rect = bounds)

                CodeShape.ROUNDED -> addRoundRect(
                    roundRect = RoundRect(
                        rect = bounds,
                        cornerRadius = CornerRadius(x = bounds.minDimension * cornerRadius),
                    ),
                )

                CodeShape.CIRCLE -> addOval(oval = bounds)
            }
        }
        clipPath(path = path) {
            drawImage(
                image = image,
                dstOffset = IntOffset(x = bounds.left.roundToInt(), y = bounds.top.roundToInt()),
                dstSize = IntSize(width = bounds.width.roundToInt(), height = bounds.height.roundToInt()),
            )
        }
    }
}
