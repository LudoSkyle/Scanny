package fr.skyle.scanny.platform.clipboard

import android.content.ClipData
import androidx.compose.ui.platform.ClipEntry

internal actual fun textClipEntry(text: String): ClipEntry =
    ClipEntry(ClipData.newPlainText(null, text))

// The first item only, as a paste in a text field takes it. Android never refuses it to the app in front
internal actual fun ClipEntry.pastedText(): PastedText =
    clipData.takeIf { clipData -> clipData.itemCount > 0 }
        ?.getItemAt(0)
        ?.text
        ?.toString()
        ?.let(PastedText::Text)
        ?: PastedText.None
