package com.cardgames.feature.stats

/** Every word the stats screens show, in one place. Outside a game, so plain labels — no "you". */
internal object StatsCopy {
    const val STATS = "Stats"
    const val ALL_MATCHES = "All matches"
    const val HIDE_MATCHES = "Hide matches"
    const val NONE = "—"

    /** The stats list: each game's row and the week. */
    object Overview {
        const val BY_GAME = "By game"
        const val MATCHES_WON = "matches won"
        const val DEALS_SOLVED = "deals solved"
        const val THIS_WEEK = "THIS WEEK"
        const val ALL_GAMES = "All games"
        const val NO_GAMES_YET = "No games yet"
        val DAY_INITIALS = listOf("M", "T", "W", "T", "F", "S", "S")

        fun matches(count: Int): String = counted(count, "match", "matches")

        fun gins(count: Int): String = counted(count, "gin", "gins")

        fun deals(count: Int): String = counted(count, "deal", "deals")

        fun bestTime(time: String): String = " · best $time"

        fun gamesPlayed(count: Int): String = if (count == 1) "game played" else "games played"
    }

    /** One game's page. */
    object Game {
        const val MATCHES_WON = "Matches won"
        const val GINS = "Gins"
        const val UNDERCUTS = "Undercuts"
        const val BEST_HAND = "Best hand"
        const val AVG_KNOCK_DEADWOOD = "Avg deadwood at knock"
        const val BY_OPPONENT = "By opponent"
        const val WON = "Won"
        const val LOST = "Lost"
        const val DEALS_SOLVED = "Deals solved"
        const val BEST_TIME = "Best time"
        const val AVERAGE_TIME = "Average time"
        const val FEWEST_MOVES = "Fewest moves"
        const val BEST_STREAK = "Best streak"
        const val BY_DRAW_MODE = "By draw mode"
        const val RECENT_WINS = "Recent wins"
        const val BEST = "BEST"

        fun percent(value: Int): String = "$value%"

        fun ginDetail(
            wins: Int,
            matches: Int,
            bestStreak: Int,
        ): String = "$wins of $matches · best streak $bestStreak"

        fun solitaireDetail(
            solved: Int,
            deals: Int,
            streak: Int,
        ): String = "$solved of $deals · current streak $streak"

        fun versus(opponent: String): String = " vs $opponent"

        fun drawMode(mode: Int): String = "Draw $mode"

        fun ofPlayed(
            solved: Int,
            played: Int,
        ): String = "$solved of $played"

        fun bestAndAverage(
            best: String,
            average: String,
        ): String = "Best $best · Avg $average"

        fun record(
            wins: Int,
            losses: Int,
        ): String = "$wins – $losses"
    }

    /** When a match or win was: "Today", "Yesterday", "Mon", "12 Oct". */
    object Days {
        const val TODAY = "Today"
        const val YESTERDAY = "Yesterday"
    }

    private fun counted(
        count: Int,
        one: String,
        many: String,
    ): String = "$count ${if (count == 1) one else many}"
}
