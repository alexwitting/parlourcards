package com.cardgames.feature.solitaire.board

import com.cardgames.core.domain.solitaire.KlondikeMove
import com.cardgames.core.domain.solitaire.KlondikeState
import com.cardgames.core.ui.cards.label
import com.cardgames.feature.solitaire.SolitaireCopy
import com.cardgames.feature.solitaire.SolitaireState

/**
 * The bottom panel's first row: [text], with a brass dot before it when it's a hint ([isHint]) and
 * an optional [trailing] note at the end ("2 hints left").
 */
internal data class StatusLine(
    val text: String,
    val isHint: Boolean = false,
    val trailing: String? = null,
)

/**
 * The panel's one line of text, shown only while a hint is up: the hint in words, with the hints
 * left. (The panel otherwise carries no running tips.)
 */
internal fun hintLine(state: SolitaireState): StatusLine? =
    state.hint?.let { StatusLine(state.game.describe(it), isHint = true, trailing = hintsLeftNote(state.hintsLeft)) }

/** "2 hints left" / "No hints left"; nothing when hints are unlimited. */
internal fun hintsLeftNote(hintsLeft: Int?): String? = hintsLeft?.let(SolitaireCopy.Table::hintsLeft)

/** A hint in words, from the position it was given for. */
internal fun KlondikeState.describe(move: KlondikeMove): String =
    when (move) {
        KlondikeMove.DealFromStock -> SolitaireCopy.Table.DRAW_FROM_STOCK
        KlondikeMove.RecycleWaste -> SolitaireCopy.Table.TURN_WASTE_OVER
        is KlondikeMove.TableauToFoundation -> SolitaireCopy.Table.goesHome(tableau[move.fromPile].topCard?.label())
        KlondikeMove.WasteToFoundation -> SolitaireCopy.Table.goesHome(waste.lastOrNull()?.label())
        is KlondikeMove.TableauToTableau ->
            SolitaireCopy.Table.fitsOn(tableau[move.fromPile].cards[move.cardIndex].label(), columnName(move.toPile))
        is KlondikeMove.WasteToTableau ->
            SolitaireCopy.Table.fitsOn(waste.lastOrNull()?.label(), columnName(move.toPile))
        is KlondikeMove.FoundationToTableau ->
            SolitaireCopy.Table.comesDownOnto(foundationTop(move.suit)?.label(), columnName(move.toPile))
    }

/** A column by its top card ("10♦"), or "the empty column". */
private fun KlondikeState.columnName(pile: Int): String = tableau[pile].topCard?.label() ?: SolitaireCopy.Table.EMPTY_COLUMN
