package fr.skyle.scanny.ui.core.code.image

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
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
import kotlin.math.sqrt

// The longest a logo can be for its height, or the highest for its width: a longer image is drawn in
// a logo of these proportions, not to cross the whole code
private const val MAX_LOGO_PROPORTION = 4f

/**
 * A logo cut to its [shape], the dots around it cleared by its [margin]: qrose gives a shape to the
 * blank around a logo only, draws the logo itself as a rectangle, and clears a square of the longer
 * side of a logo, placed as if it had the height of the logo, so that the blank around a logo wider
 * than high went down under it. Here the blank follows the logo, and stays centered on it.
 *
 * [cornerRadius] is a fraction of the shorter side, for a rounded logo and its blank. [margin] is a
 * fraction of the side of a square of the area of the logo, shared between its two sides, as qrose
 * clears around a square logo.
 */
internal class ShapedLogoPainter(
    private val image: ImageBitmap,
    private val shape: CodeShape,
    private val cornerRadius: Float,
    val margin: Float,
) : Painter() {

    // The proportions of the image, kept within the longest a logo can be
    override val intrinsicSize: Size = Size(
        width = max(image.width.toFloat(), image.height / MAX_LOGO_PROPORTION),
        height = max(image.height.toFloat(), image.width / MAX_LOGO_PROPORTION),
    )

    /** How many times longer than high the logo is, or higher than long: 1 for a square logo. */
    val proportion: Float = intrinsicSize.maxDimension / intrinsicSize.minDimension

    override fun DrawScope.onDraw() {
        // The image centered in the logo, without being stretched
        val scale = min(size.width / image.width, size.height / image.height)
        val imageSize = Size(width = image.width * scale, height = image.height * scale)
        val bounds = Rect(
            offset = Offset(x = (size.width - imageSize.width) / 2, y = (size.height - imageSize.height) / 2),
            size = imageSize,
        )

        if (margin > 0f) {
            val blank = bounds.inflate(delta = margin * sqrt(bounds.width * bounds.height) / 2)
            drawPath(path = shapePath(bounds = blank), color = Color.Black, blendMode = BlendMode.Clear)
        }

        clipPath(path = shapePath(bounds = bounds)) {
            drawImage(
                image = image,
                dstOffset = IntOffset(x = bounds.left.roundToInt(), y = bounds.top.roundToInt()),
                dstSize = IntSize(width = bounds.width.roundToInt(), height = bounds.height.roundToInt()),
            )
        }
    }

    private fun shapePath(bounds: Rect): Path =
        Path().apply {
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
}
