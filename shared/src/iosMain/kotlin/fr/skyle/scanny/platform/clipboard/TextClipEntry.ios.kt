package fr.skyle.scanny.platform.clipboard

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.platform.ClipEntry

internal actual fun textClipEntry(text: String): ClipEntry =
    // The only way Compose gives to build a text entry on iOS, still experimental
    @OptIn(ExperimentalComposeUiApi::class)
    ClipEntry.withPlainText(text)

// Read from the pasteboard only now: iOS asks the user to allow the paste of a text from another app,
// unless allowed for good in the settings of the app. A pasteboard that holds a text, read as none, was
// refused: whether it holds one is known without asking
@OptIn(ExperimentalComposeUiApi::class)
internal actual fun ClipEntry.pastedText(): PastedText {
    val text = getPlainText()
    return when {
        text != null -> PastedText.Text(text = text)
        hasPlainText() -> PastedText.NotAllowed
        else -> PastedText.None
    }
}
