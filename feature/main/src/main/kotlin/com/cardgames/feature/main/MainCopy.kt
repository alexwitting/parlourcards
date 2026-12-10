package com.cardgames.feature.main

/**
 * Every word Home and Settings show, in one place. Outside a game the text reads as plain labels —
 * no "you" — and says only what the screen doesn't already show.
 */
internal object MainCopy {
    const val APP_NAME = "Parlour Cards"
    const val SETTINGS = "Settings"
    const val STATS = "Stats"
    const val RULES = "Rules"
    const val GAMES = "Games"

    object Home {
        const val GOOD_MORNING = "Good morning"
        const val GOOD_AFTERNOON = "Good afternoon"
        const val GOOD_EVENING = "Good evening"
        const val CONTINUE_MATCH = "Continue match"
        const val CONTINUE_DEAL = "Continue deal"
        const val NOT_PLAYED = "Not played"

        /** A tablet game card's button. */
        const val CONTINUE = "Continue"
        const val NEW_MATCH = "New match"
        const val PLAY = "Play"

        /** The Continue card's corner: "Hand 7", "104 moves · 6:23". */
        fun ginWhere(hand: Int): String = "Hand $hand"

        fun solitaireWhere(
            moves: Int,
            time: String,
        ): String = "$moves moves · $time"

        fun ginTitle(opponent: String): String = "Gin Rummy vs $opponent"

        fun solitaireTitle(drawCount: Int): String = "Solitaire · Draw $drawCount"

        /** Gin's row: the record against the latest rival, from the player's side. */
        fun ginRecord(
            opponent: String,
            wins: Int,
            losses: Int,
        ): String = "$wins – $losses vs $opponent"

        fun matchesWon(
            won: Int,
            played: Int,
        ): String = "Won $won of $played matches"

        fun dealsWon(
            won: Int,
            played: Int,
        ): String = "Won $won of $played deals"

        fun bestTime(time: String): String = "Best time $time"
    }

    object SettingsPage {
        const val TABLE_THEME = "TABLE THEME"
        const val SOUND_AND_FEEL = "Sound & feel"
        const val SOUNDS = "Sounds"
        const val HAPTICS = "Haptics"
        const val CARD_SPEED = "Card speed"
        const val REDUCE_MOTION = "Reduce motion"
        const val REDUCE_MOTION_CAPTION = "Fades instead of card flights"
        const val ABOUT = "About"
        const val HOW_TO_PLAY = "How to play"
        const val VERSION = "Version"
        const val UNKNOWN_VERSION = "?"
        const val SLOW = "Slow"
        const val NORMAL = "Normal"
        const val FAST = "Fast"
        const val SAVE_FAILED = "Couldn't save the setting"

        // Gin
        const val OPPONENT = "Opponent"
        const val MATCH = "Match"
        const val PLAY_TO = "Play to"
        const val GIN_BONUS = "Gin bonus"
        const val OFF = "Off"
        const val BIG_GIN = "Big Gin"
        const val FROM_NEXT_MATCH = "Applies from the next match."
        const val HELPERS = "Helpers"
        const val MELD_HINTS = "Meld hints"
        const val CONFIRM_KNOCK = "Confirm before knocking"
        const val HINTS_PER_HAND = "Hints per hand"
        const val PLAYS_IT_SAFE = "plays it safe"
        const val KNOCKS_EARLY = "knocks early"
        const val PLAYS_TO_WIN = "plays to win"

        // Solitaire
        const val DRAW_MODE = "Draw mode"
        const val DEALS = "Deals"
        const val DRAW = "Draw"
        const val WINNABLE_DEALS = "Winnable deals"
        const val WINNABLE_DEALS_CAPTION = "Every deal can be won"
        const val FROM_NEXT_DEAL = "Applies from the next deal."
        const val HINTS_PER_DEAL = "Hints per deal"
        const val UNLIMITED_SYMBOL = "∞"

        fun rival(
            level: String,
            style: String,
        ): String = "$level · $style"

        fun bonus(points: Int): String = "+$points"

        fun bigGinCaption(points: Int): String = "+$points for gin using all 11 cards"

        fun drawMode(count: Int): String = "Draw $count"

        /** A game's row in the list: "Rosa · to 100", "Draw 1 · winnable deals". */
        fun ginSummary(
            opponent: String,
            target: Int,
        ): String = "$opponent · to $target"

        fun solitaireSummary(
            drawCount: Int,
            winnable: Boolean,
        ): String = "Draw $drawCount · ${if (winnable) "winnable deals" else "random deals"}"
    }
}
