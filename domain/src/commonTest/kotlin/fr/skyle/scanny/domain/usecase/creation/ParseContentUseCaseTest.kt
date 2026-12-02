package fr.skyle.scanny.domain.usecase.creation

import fr.skyle.scanny.domain.model.BarcodeContent
import fr.skyle.scanny.domain.model.WifiEncryption
import kotlin.test.Test
import kotlin.test.assertEquals

class ParseContentUseCaseTest {

    private val parseContentUseCase = ParseContentUseCaseImpl()

    @Test
    fun `a text in a format scanny knows is read as its content`() {
        // When
        val content = parseContentUseCase(rawValue = "WIFI:T:WPA;S:Home;P:secret;;")

        // Then
        assertEquals(
            expected = BarcodeContent.Wifi(
                ssid = "Home",
                encryption = WifiEncryption.WPA,
                password = "secret",
            ),
            actual = content,
        )
    }

    @Test
    fun `a text in no format scanny knows is read as a text`() {
        // When
        val content = parseContentUseCase(rawValue = "Meet at noon")

        // Then
        assertEquals(
            expected = BarcodeContent.Text(text = "Meet at noon"),
            actual = content,
        )
    }
}
