package fr.skyle.scanny.fake

import fr.skyle.scanny.domain.model.BarcodeContent
import fr.skyle.scanny.domain.usecase.creation.ParseContentUseCase

/** Reads the texts of [contents] as their content, any other as a text. */
internal class FakeParseContentUseCase(
    private val contents: Map<String, BarcodeContent> = emptyMap(),
) : ParseContentUseCase {

    val parsedValues = mutableListOf<String>()

    override fun invoke(rawValue: String): BarcodeContent {
        parsedValues += rawValue
        return contents[rawValue] ?: BarcodeContent.Text(text = rawValue)
    }
}
