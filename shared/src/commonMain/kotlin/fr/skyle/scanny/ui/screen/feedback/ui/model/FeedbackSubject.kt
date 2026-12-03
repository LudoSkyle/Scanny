package fr.skyle.scanny.ui.screen.feedback.ui.model

/** What a feedback is about, and the tag that sorts it in the mailbox of Scanny. */
enum class FeedbackSubject(val tag: String) {
    SCAN(tag = "[SCAN]"),
    CODE_DETECTION(tag = "[CODE_DETECTION]"),
    CREATION(tag = "[CREATION]"),
    CODE_STYLE(tag = "[CODE_STYLE]"),
    SHARING(tag = "[SHARING]"),
    HISTORY(tag = "[HISTORY]"),
    APP_DESIGN(tag = "[APP_DESIGN]"),
    TRANSLATION(tag = "[TRANSLATION]"),
    BUG(tag = "[BUG]"),
    IDEA(tag = "[IDEA]"),
    OTHER(tag = "[OTHER]"),
}
