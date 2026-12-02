package fr.skyle.scanny.domain.usecase.creation

import fr.skyle.scanny.domain.model.BarcodeContent
import fr.skyle.scanny.domain.payload.BarcodeContentParser

/** The content a text holds, read as the text of a scanned code: a text when nothing else is recognized. */
interface ParseContentUseCase {

    operator fun invoke(rawValue: String): BarcodeContent
}

internal class ParseContentUseCaseImpl : ParseContentUseCase {

    override fun invoke(rawValue: String): BarcodeContent =
        BarcodeContentParser.parse(rawValue = rawValue)
}
