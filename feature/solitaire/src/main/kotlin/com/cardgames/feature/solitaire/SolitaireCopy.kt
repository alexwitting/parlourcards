package com.cardgames.feature.solitaire

/** Every word Solitaire shows, in one place, by where it appears. */
internal object SolitaireCopy {
    const val TIME = "Time"
    const val MOVES = "Moves"
    const val STREAK = "Streak"

    fun drawMode(drawCount: Int): String = "Klondike · Draw $drawCount"

    /** The top bar, the pause menu, the dialogs and the save errors. */
    object Screen {
        const val START_NEW_GAME = "Start a new game?"
        const val NEW_GAME = "New game"
        const val RESTART_DEAL_QUESTION = "Restart this deal?"
        const val RESTART = "Restart"
        const val RESTART_DETAIL = "The same deal starts again. Undo brings your game back."
        const val LEAVE_GAME = "Leave game"
        const val RESTART_DEAL = "Restart this deal"
        const val REDO = "Redo"
        const val RECORD_ABANDON_FAILED = "Couldn't record the abandoned game"
        const val SAVE_GAME_FAILED = "Couldn't save your game"
        const val RECORD_WIN_FAILED = "Couldn't record the win"
    }

    /** The table: the tools, the panel's messages, and the hint lines. */
    object Table {
        const val AUTO_COMPLETE = "Auto-complete"
        const val COMPLETE = "Complete"
        const val RESTART = "Restart"
        const val NEW = "New"
        const val NEW_DEAL = "New deal"
        const val NO_MOVES_LEFT = "No moves left"
        const val NO_HINTS_LEFT = "No hints left"
        const val DRAW_FROM_STOCK = "Draw from the stock."
        const val TURN_WASTE_OVER = "Turn the waste back over."
        const val EMPTY_COLUMN = "the empty column"

        fun hintsLeft(count: Int): String =
            when (count) {
                0 -> NO_HINTS_LEFT
                1 -> "1 hint left"
                else -> "$count hints left"
            }

        fun goesHome(card: String?): String = "$card can go home to its foundation."

        fun fitsOn(
            card: String?,
            column: String,
        ): String = "$card fits on $column."

        fun comesDownOnto(
            card: String?,
            column: String,
        ): String = "$card can come down onto $column."
    }

    /** The Solved screen. */
    object Solved {
        const val TITLE = "Solved"
        const val DEAL_AGAIN = "Deal again"
        const val BACK_TO_GAMES = "Back to games"
        const val NEW_BEST = "A new best time"

        fun bestStill(time: String): String = "Best time is still $time"

        fun wonDeals(
            won: Int,
            played: Int,
            percent: Int,
        ): String = "Won $won of $played deals · $percent%"
    }
}
