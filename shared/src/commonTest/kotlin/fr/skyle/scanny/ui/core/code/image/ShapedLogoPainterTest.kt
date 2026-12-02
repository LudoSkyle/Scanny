package fr.skyle.scanny.ui.core.code.image

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.translate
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
    fun `a logo keeps the proportions of its image`() {
        // When
        val painter = painter()

        // Then
        assertEquals(
            expected = Size(width = 4f, height = 2f) to 2f,
            actual = painter.intrinsicSize to painter.proportion,
        )
    }

    @Test
    fun `a logo is never more than four times longer than high`() {
        // When
        val painter = ShapedLogoPainter(
            image = ImageBitmap(width = 10, height = 1),
            shape = CodeShape.SQUARE,
            cornerRadius = 0.25f,
            margin = 0f,
        )

        // Then
        assertEquals(
            expected = Size(width = 10f, height = 2.5f) to 4f,
            actual = painter.intrinsicSize to painter.proportion,
        )
    }

    @Test
    fun `an image is centered in its logo without being stretched`() {
        // When
        val pixels = drawn(painter = painter(), left = 0f, top = 0f, width = 100f, height = 100f)

        // Then
        // Across the whole width in the middle, nothing above it nor below it
        assertTrue(pixels[50, 50].isRed(), "The center is ${pixels[50, 50]}")
        assertTrue(pixels[2, 50].isRed(), "The left edge is ${pixels[2, 50]}")
        assertTrue(pixels[97, 50].isRed(), "The right edge is ${pixels[97, 50]}")
        assertTrue(pixels[50, 10].isBlack(), "Above the image is ${pixels[50, 10]}")
        assertTrue(pixels[50, 90].isBlack(), "Below the image is ${pixels[50, 90]}")
    }

    @Test
    fun `the blank around a logo follows it and is as wide on each side`() {
        // When
        // A logo of 60 by 30 in the middle of the canvas: a quarter of the side of a square of its
        // area, about 42, cleared around it, about 5 on each side
        val pixels = drawn(painter = painter(margin = 0.25f), left = 20f, top = 35f, width = 60f, height = 30f)

        // Then
        assertTrue(pixels[50, 50].isRed(), "The logo is ${pixels[50, 50]}")
        assertTrue(pixels[50, 32].alpha == 0f, "Above the logo is ${pixels[50, 32]}")
        assertTrue(pixels[50, 67].alpha == 0f, "Below the logo is ${pixels[50, 67]}")
        assertTrue(pixels[17, 50].alpha == 0f, "Left of the logo is ${pixels[17, 50]}")
        assertTrue(pixels[82, 50].alpha == 0f, "Right of the logo is ${pixels[82, 50]}")
        assertTrue(pixels[50, 26].isBlack(), "Beyond the blank above is ${pixels[50, 26]}")
        assertTrue(pixels[50, 73].isBlack(), "Beyond the blank below is ${pixels[50, 73]}")
    }

    @Test
    fun `a logo with no margin clears nothing around it`() {
        // When
        val pixels = drawn(painter = painter(margin = 0f), left = 20f, top = 35f, width = 60f, height = 30f)

        // Then
        assertTrue(pixels[50, 32].isBlack(), "Above the logo is ${pixels[50, 32]}")
    }

    @Test
    fun `a round logo and its blank are cut to its own shape`() {
        // When
        val pixels = drawn(
            painter = painter(shape = CodeShape.CIRCLE, margin = 0.25f),
            left = 20f,
            top = 35f,
            width = 60f,
            height = 30f,
        )

        // Then
        // An oval across the middle, in an oval blank: the corner of the blank left as it was
        assertTrue(pixels[50, 50].isRed(), "The center is ${pixels[50, 50]}")
        assertTrue(pixels[22, 50].isRed(), "The left end is ${pixels[22, 50]}")
        assertTrue(pixels[50, 32].alpha == 0f, "Above the logo, in its blank, is ${pixels[50, 32]}")
        assertTrue(pixels[16, 31].isBlack(), "The top left corner of the blank is ${pixels[16, 31]}")
    }

    private fun painter(
        shape: CodeShape = CodeShape.SQUARE,
        margin: Float = 0f,
    ): ShapedLogoPainter =
        ShapedLogoPainter(
            image = WIDE_RED_PNG.decodeToImageBitmap(),
            shape = shape,
            cornerRadius = 0.25f,
            margin = margin,
        )

    // Drawn at [left, top], on a black square of 100 pixels a side
    private fun drawn(
        painter: Painter,
        left: Float,
        top: Float,
        width: Float,
        height: Float,
    ): PixelMap {
        val bitmap = ImageBitmap(width = SIDE, height = SIDE)
        CanvasDrawScope().draw(
            density = Density(density = 1f),
            layoutDirection = LayoutDirection.Ltr,
            canvas = Canvas(image = bitmap),
            size = Size(width = SIDE.toFloat(), height = SIDE.toFloat()),
        ) {
            drawRect(color = Color.Black)
            translate(left = left, top = top) {
                with(painter) {
                    draw(size = Size(width = width, height = height))
                }
            }
        }
        return bitmap.toPixelMap()
    }

    private fun Color.isRed(): Boolean =
        alpha > 0.97f && abs(red - RED.red) < TOLERANCE && abs(green - RED.green) < TOLERANCE &&
            abs(blue - RED.blue) < TOLERANCE

    private fun Color.isBlack(): Boolean =
        alpha > 0.97f && red < TOLERANCE && green < TOLERANCE && blue < TOLERANCE

    private companion object {
        const val SIDE = 100
        val RED = Color(0xFFB71C1C)
        const val TOLERANCE = 0.03f
    }
}
