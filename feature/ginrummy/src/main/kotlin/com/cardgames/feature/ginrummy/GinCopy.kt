package com.cardgames.feature.ginrummy

/**
 * Every word Gin shows, in one place, by where it appears. During a game the text speaks to the
 * player ("You knocked", "Your hand") — it's you against a rival. The new-match screen, before a
 * game, reads as plain labels.
 */
internal object GinCopy {
    const val YOU = "You"
    const val NEXT_HAND = "Next hand"
    const val NEW_MATCH = "New match"
    const val HOME = "Home"
    const val PASS = "Pass"
    const val KNOCK = "Knock"
    const val GIN = "Gin"
    const val BIG_GIN = "Big Gin"
    const val DEADWOOD = "Deadwood"

    fun rematch(opponent: String): String = "Rematch $opponent"

    fun take(card: String): String = "Take $card"

    fun handPill(
        hand: Int,
        target: Int,
    ): String = "Hand $hand · First to $target"

    fun boxes(
        mine: Int,
        theirs: Int,
    ): String = "boxes $mine – $theirs"

    /** The top bar, the pause menu and the save errors. */
    object Screen {
        const val LEAVE_MATCH = "Leave match"
        const val RESTART_HAND = "Restart this hand"
        const val REDO = "Redo"
        const val SAVE_SETTING_FAILED = "Couldn't save the setting"
        const val RECORD_ABANDON_FAILED = "Couldn't record the abandoned match"
        const val RECORD_RESULT_FAILED = "Couldn't record the match result"
        const val SAVE_GAME_FAILED = "Couldn't save your game"

        fun pauseOverline(
            hand: Int,
            opponent: String,
        ): String = "Hand $hand · vs $opponent"
    }

    /** The table: the piles, the hands, the opponent's corner and what it says. */
    object Table {
        const val STOCK = "Stock"
        const val DRAW_BLIND = "Draw blind"
        const val DISCARD = "Discard"
        const val TAP_TO_DISCARD = "Tap to discard"
        const val MAKES_A_MELD = "Makes a meld"
        const val TAKE = "Take"
        const val NEW_CARD = "NEW"
        const val THINKING = "Thinking"
        const val YOUR_PICK = "Your pick!"
        const val YOUR_DRAW = "Your draw!"
        const val YOUR_MOVE = "Your move!"

        fun boxesBanner(
            mine: Int,
            theirs: Int,
        ): String = "BOXES $mine – $theirs"

        fun levelChip(level: String): String = "$level bot"

        fun cardCount(count: Int): String = if (count == 1) "1 card" else "$count cards"

        /** A selected card's effect on the deadwood: "+3 pts", "−5 pts". */
        fun pointsChange(change: Int): String = if (change > 0) "+$change pts" else "−${-change} pts"
    }

    /** The feed's verbs: "Rosa passed on 6♥", "Rosa took K♣ · and made a new meld". */
    object Feed {
        const val PASSED_ON = "passed on"
        const val DREW = "drew from the stock"
        const val WENT_GIN = "went gin"
        const val KNOCKED = "knocked"
        const val DISCARDED = "discarded"
        const val TOOK = "took"
        const val MADE_A_MELD = "and made a new meld"
    }

    /** The bottom panel: what's happening, offers and prompts, and the deadwood meter. */
    object Panel {
        const val HAND_BLOCKED = "Hand blocked"
        const val HAND_BLOCKED_DETAIL = "Only two cards left in the stock, so nobody scores."
        const val REDEAL = "Redeal"
        const val KEEP_PLAYING = "Keep playing"
        const val GO_GIN = "Go Gin"
        const val GO_BIG_GIN = "Go Big Gin"
        const val NOT_YET = "Not yet"
        const val KNOCK_READY = "Knock ready"

        fun wentGin(
            who: String,
            bigGin: Boolean,
        ): String = "$who went ${if (bigGin) "Big Gin" else "gin"}!"

        fun youKnocked(opponent: String): String = "You knocked. $opponent lays off what fits…"

        fun theyKnocked(opponent: String): String = "$opponent knocked. Laying off what fits…"

        fun knockWith(card: String): String = "Knock with $card?"

        fun deadwoodNote(deadwood: Int): String = "$deadwood deadwood"

        fun cantThrowBack(card: String): String = "You can't throw back the $card you just took."

        fun wouldMeld(
            card: String,
            partners: List<String>,
        ): String = "$card would meld with your ${partners.joinToString(" and ")}"

        fun theirTurn(opponent: String): String = "$opponent's turn"

        fun over(points: Int): String = "$points over"
    }

    /** The GIN! screen and the hand results. */
    object Results {
        const val GIN_SHOUT = "GIN!"
        const val GIN_BONUS = "Gin bonus"
        const val BIG_GIN_BONUS = "Big Gin bonus"
        const val THIS_HAND = "This hand"
        const val RUN = "RUN"
        const val SET = "SET"
        const val YOUR_HAND = "Your hand"

        fun ginOverline(hand: Int): String = "Hand $hand · Zero deadwood"

        fun handOverline(
            hand: Int,
            what: String,
        ): String = "Hand $hand · $what"

        fun theirDeadwood(opponent: String): String = "$opponent's deadwood"

        fun theirHand(opponent: String): String = "$opponent's hand"

        fun points(points: Int): String = "+$points points"

        fun plus(points: Int): String = "+$points"
    }

    /** The match result and its record lines. */
    object Match {
        const val FINAL = "FINAL"
        const val THATS_THE_MATCH = "And that's the match!"
        const val YOU_TAKE_THE_MATCH = "You take the match"
        const val YOUR_HIGHLIGHTS = "Your highlights"
        const val EASIER_RIVAL = "Try an easier rival"
        const val BEST_HAND = "Best hand"
        const val AHEAD_OVERALL = "Still ahead overall"
        const val BEHIND_OVERALL = "Behind overall"
        const val LEVEL_OVERALL = "Level overall"

        fun toTheMatch(points: Int): String = "$points points from the match · "

        fun finalRace(
            mine: Int,
            theirs: Int,
            opponent: String,
        ): String = "You $mine – $theirs $opponent · "

        fun boxesLine(
            mine: Int,
            theirs: Int,
        ): String = "Boxes $mine – $theirs"

        fun goal(target: Int): String = "Goal $target"

        fun matchOver(hands: Int): String = "Match over · $hands hands"

        fun theyTakeTheMatch(opponent: String): String = "$opponent takes this one"

        fun gins(count: Int): String = if (count == 1) "Gin" else "Gins"

        fun undercuts(count: Int): String = if (count == 1) "Undercut" else "Undercuts"

        fun inMatches(record: String): String = "$record in matches"
    }

    /** The words inside the result screens' headlines and lines (see `GinResultText.kt`). */
    object Outcome {
        const val ZERO_DEADWOOD = "Zero deadwood"
        const val BLOCKED = "Blocked"
        const val HAND_BLOCKED = "Hand blocked"
        const val YOU_UNDERCUT = "Undercut! You win the hand"
        const val YOU_WIN_HAND = "You win the hand!"
        const val GIN_NAME = "gin"
        const val BIG_GIN_NAME = "Big Gin"
        const val A_CLOSE_ONE = "A close one."
        const val UNDERCUT_BONUS = "undercut bonus"
        const val GIN_BONUS = "gin bonus"

        fun knocked(who: String): String = "$who knocked"

        fun theyUndercut(opponent: String): String = "$opponent undercut you"

        fun wentGin(
            who: String,
            gin: String,
        ): String = "$who went $gin!"

        fun theyWinHand(opponent: String): String = "$opponent wins the hand"

        fun ginTookIt(
            who: String,
            gin: String,
        ): String = "$who went $gin to take it."

        fun wellPlayed(target: Int): String = "First to $target. Well played."

        fun soClose(short: Int): String = "So close. You were $short points from winning."

        fun laidOffOnYours(
            opponent: String,
            cards: String,
        ): String = "$opponent laid off $cards on your melds"

        fun youLaidOff(
            opponent: String,
            cards: String,
        ): String = "You laid off $cards on $opponent's melds"
    }

    /** The new-match screen — outside a game, so plain labels. */
    object Setup {
        const val START_NEW_MATCH = "Start a new match?"
        const val BACK = "Back"
        const val PLAY_TO = "Play to"
        const val HOUSE_RULES = "House rules"
        const val GIN_BONUS = "Gin bonus"
        const val HINTS = "Hints"
        const val OFF = "Off"
        const val UNLIMITED = "Unlimited"
        const val DEAL = "Deal"
        const val QUICK = "Quick"
        const val CLASSIC = "Classic"
        const val MARATHON = "Marathon"
        const val SAVE_FAILED = "Couldn't save the match settings"

        fun ginBonusCaption(points: Int): String = "+$points for gin"

        fun bigGinCaption(points: Int): String = "+$points for gin using all 11 cards"

        fun hintsPerHand(count: Int): String = "$count per hand"
    }
}
