package fr.skyle.scanny.ui.core.code.image

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import fr.skyle.scanny.domain.model.CodeShape
import fr.skyle.scanny.ui.test.ComposeTest
import fr.skyle.scanny.ui.test.WIDE_RED_PNG
import org.jetbrains.compose.resources.decodeToImageBitmap
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

// A logo drawn for real: on the JVM, through the native graphics of Robolectric
internal class ShapedLogoPainterTest : ComposeTest() {

    @Test
    fun `a logo wider than high takes a square`() {
        // When
        val painter = painter(shape = CodeShape.SQUARE)

        // Then
        assertEquals(expected = Size(width = 4f, height = 4f), actual = painter.intrinsicSize)
    }

    @Test
    fun `a logo wider than high is centered in its square without being stretched`() {
        // When
        val pixels = painter(shape = CodeShape.SQUARE).drawn()

        // Then
        // Across the whole width in the middle, nothing above it nor below it
        assertTrue(pixels[50, 50].isRed(), "The center is ${pixels[50, 50]}")
        assertTrue(pixels[2, 50].isRed(), "The left edge is ${pixels[2, 50]}")
        assertTrue(pixels[97, 50].isRed(), "The right edge is ${pixels[97, 50]}")
        assertTrue(pixels[50, 10].alpha == 0f, "Above the logo is ${pixels[50, 10]}")
        assertTrue(pixels[50, 90].alpha == 0f, "Below the logo is ${pixels[50, 90]}")
    }

    @Test
    fun `a round logo wider than high is cut to its own shape in its square`() {
        // When
        val pixels = painter(shape = CodeShape.CIRCLE).drawn()

        // Then
        // An oval across the middle: its center and its ends drawn, the corners of the image cut
        assertTrue(pixels[50, 50].isRed(), "The center is ${pixels[50, 50]}")
        assertTrue(pixels[3, 50].isRed(), "The left end is ${pixels[3, 50]}")
        assertTrue(pixels[2, 27].alpha == 0f, "The top left corner is ${pixels[2, 27]}")
    }

    private fun painter(shape: CodeShape): Painter =
        ShapedLogoPainter(
            image = WIDE_RED_PNG.decodeToImageBitmap(),
            shape = shape,
            cornerRadius = 0.25f,
        )

    // Drawn in a square of 100 pixels a side
    private fun Painter.drawn(): PixelMap {
        val bitmap = ImageBitmap(width = SIDE, height = SIDE)
        CanvasDrawScope().draw(
            density = Density(density = 1f),
            layoutDirection = LayoutDirection.Ltr,
            canvas = Canvas(image = bitmap),
            size = Size(width = SIDE.toFloat(), height = SIDE.toFloat()),
        ) {
            draw(size = size)
        }
        return bitmap.toPixelMap()
    }

    private fun Color.isRed(): Boolean =
        alpha > 0.97f && abs(red - RED.red) < TOLERANCE && abs(green - RED.green) < TOLERANCE &&
            abs(blue - RED.blue) < TOLERANCE

    private companion object {
        const val SIDE = 100
        val RED = Color(0xFFB71C1C)
        const val TOLERANCE = 0.03f
    }
}
