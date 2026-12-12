package com.cardgames.core.ui.text

/**
 * The words the shared chrome shows — the pause menu, the top bar's buttons, dialogs, How to play.
 * The games' and screens' own text is in each feature's `*Copy.kt`; names and records in
 * `GameText.kt`; the rules themselves in `rules/RulesBlock.kt`.
 */
object UiCopy {
    const val BACK = "Back"
    const val CLOSE = "Close"
    const val PAUSE = "Pause"
    const val PAUSED = "Paused"
    const val RESUME = "Resume"
    const val SETTINGS = "Settings"
    const val HOW_TO_PLAY = "How to play"
    const val KEEP_PLAYING = "Keep playing"
    const val UNDO = "Undo"
    const val HINT = "Hint"
    const val ABANDON_COUNTS_AS_LOSS = "Your current game will count as a loss."
}
