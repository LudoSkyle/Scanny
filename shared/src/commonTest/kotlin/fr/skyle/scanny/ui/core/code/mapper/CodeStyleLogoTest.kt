package fr.skyle.scanny.ui.core.code.mapper

import fr.skyle.scanny.domain.model.CodeLogoMargin
import fr.skyle.scanny.domain.model.CodeStyle
import fr.skyle.scanny.ui.core.code.image.ShapedLogoPainter
import fr.skyle.scanny.ui.test.ComposeTest
import fr.skyle.scanny.ui.test.RED_PNG
import fr.skyle.scanny.ui.test.WIDE_RED_PNG
import io.github.alexzhirkevich.qrose.options.QrLogoPadding
import kotlin.math.abs
import kotlin.math.sqrt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

// A logo read for real: on the JVM, through the native graphics of Robolectric
internal class CodeStyleLogoTest : ComposeTest() {

    @Test
    fun `the dots around a logo are cleared by its margin and left under it without one`() {
        // When
        val logos = CodeLogoMargin.entries.associateWith { margin ->
            CodeStyle(
                logo = RED_PNG,
                logoMargin = margin,
            ).toQrOptions().logo
        }

        // Then
        // Cleared by the logo itself: qrose clears nothing
        assertEquals(
            expected = mapOf(
                CodeLogoMargin.NONE to (0f to QrLogoPadding.Empty),
                CodeLogoMargin.NORMAL to (0.1f to QrLogoPadding.Empty),
                CodeLogoMargin.LARGE to (0.25f to QrLogoPadding.Empty),
            ),
            actual = logos.mapValues { (_, logo) -> (logo.painter as ShapedLogoPainter).margin to logo.padding },
        )
    }

    @Test
    fun `a logo twice as wide as high takes the area of a square one`() {
        // When
        val square = CodeStyle(logo = RED_PNG).toQrOptions().logo.size
        val wide = CodeStyle(logo = WIDE_RED_PNG).toQrOptions().logo.size

        // Then
        // qrose gives the shorter side this fraction of the code, the longer side twice as much
        assertEquals(expected = 0.2f, actual = square)
        assertTrue(abs(wide - 0.2f / sqrt(2f)) < 0.0001f, "The logo takes $wide of the code")
    }
}
