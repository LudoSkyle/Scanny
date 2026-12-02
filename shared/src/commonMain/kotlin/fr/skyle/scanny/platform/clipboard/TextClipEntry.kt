package fr.skyle.scanny.platform.clipboard

import androidx.compose.ui.platform.ClipEntry

/** What to give to the clipboard to copy a text: Compose builds it differently on each platform. */
internal expect fun textClipEntry(text: String): ClipEntry

/** What an entry of the clipboard gives to paste: Compose reads it differently on each platform. */
internal expect fun ClipEntry.pastedText(): PastedText

internal sealed interface PastedText {

    data class Text(val text: String) : PastedText

    data object None : PastedText

    // iOS asks the user to allow a paste from another app: a text refused is not read
    data object NotAllowed : PastedText
}
