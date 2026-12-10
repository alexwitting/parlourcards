package com.cardgames.core.domain.solitaire

import com.cardgames.core.domain.cards.Card
import com.cardgames.core.domain.cards.Suit
import com.cardgames.core.testing.card
import com.cardgames.core.testing.cards
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class KlondikeDeadEndTest {
    private val emptyPile = TableauPile(emptyList(), 0)

    private fun state(
        tableau: List<TableauPile> = emptyList(),
        foundations: Map<Suit, Int> = emptyMap(),
        stock: List<Card> = emptyList(),
        waste: List<Card> = emptyList(),
        drawCount: Int = 1,
    ) = KlondikeState(
        seed = 0L,
        drawCount = drawCount,
        tableau = tableau + List(7 - tableau.size) { emptyPile },
        foundations = Suit.entries.associateWith { foundations[it] ?: 0 },
        stock = stock,
        waste = waste,
    )

    @Test
    fun `cards that can never go anywhere, however often the stock goes round, are a dead end`() {
        assertTrue(KlondikeDeadEnd.isDeadEnd(state(stock = cards("5♣ 7♦"), waste = cards("9♠"))))
    }

    @Test
    fun `a real draw-3 dead end is proven in a few thousand positions, whatever order the columns are in`() {
        // From a game on the phone: nothing in the stock or waste can go anywhere, and shuffling the
        // runs, the empty column and the foundations' tops around never frees the A♣ or the K♣.
        // Counted column by column, this took 28,800 positions — too many for the phone's time limit.
        val position =
            state(
                tableau =
                    listOf(
                        TableauPile(cards("K♠ Q♦ J♣ 10♥ 9♣ 8♥ 7♣ 6♥ 5♠ 4♦ 3♣"), 0),
                        emptyPile,
                        TableauPile(cards("6♣ 5♥"), 0),
                        TableauPile(cards("K♣ 7♠ 6♦"), 1),
                        TableauPile(cards("A♣ 8♠ Q♥ J♠"), 2),
                        TableauPile(cards("K♦ Q♠ J♥ 10♣ 9♦ 8♣ 7♦ 6♠ 5♦ 4♣ 3♦ 2♣"), 0),
                        TableauPile(cards("K♥ Q♣"), 0),
                    ),
                foundations = mapOf(Suit.DIAMONDS to 2, Suit.HEARTS to 2, Suit.SPADES to 4),
                stock = cards("4♥ 7♥ 10♦ 5♣"),
                waste = cards("9♠ 10♠ 9♥ J♦ 3♥ 8♦"),
                drawCount = 3,
            )

        assertTrue(KlondikeDeadEnd.isDeadEnd(position, nodeBudget = 5_000))
    }

    @Test
    fun `a proof covers where a dead game's remaining moves lead, but not a card pulled off a foundation`() {
        val position = state(stock = cards("5♣ 7♦"), waste = cards("9♠"), foundations = mapOf(Suit.HEARTS to 2))
        // The 2♥ can come down only onto a black 3 — give it one.
        val withThree = position.copy(tableau = listOf(TableauPile(cards("K♣ 3♠"), 1)) + List(6) { emptyPile })

        val proof = requireNotNull(KlondikeDeadEnd.prove(withThree))

        assertTrue(withThree in proof)
        val drawn = KlondikeEngine.apply(withThree, KlondikeMove.DealFromStock)
        assertTrue(drawn in proof)
        assertTrue(KlondikeDeadEnd.isDeadEnd(drawn))
        val pulled = KlondikeEngine.apply(withThree, KlondikeMove.FoundationToTableau(Suit.HEARTS, 0))
        assertFalse(pulled in proof)
        assertFalse(KlondikeDeadEnd.isDeadEnd(pulled))
    }

    @Test
    fun `a position that isn't a dead end has no proof`() {
        assertNull(KlondikeDeadEnd.prove(state(waste = listOf(card("A♦")))))
    }

    @Test
    fun `a search told to stop never claims a dead end`() {
        val deadEnd = state(stock = cards("5♣ 7♦"), waste = cards("9♠"))

        assertFalse(KlondikeDeadEnd.isDeadEnd(deadEnd, stop = { true }))
    }

    @Test
    fun `a playable card deep in a draw-3 stock is not a dead end`() {
        val position = state(stock = cards("A♥ 5♣ 7♦ 9♠ J♣"), drawCount = 3)

        assertFalse(KlondikeDeadEnd.isDeadEnd(position))
    }

    @Test
    fun `a waste card played to a column to free a turn-over is not a dead end`() {
        // 10♠ goes on the J♦, then the 9♥ onto it, turning the K♣ over.
        val position =
            state(
                tableau = listOf(TableauPile(cards("K♣ 9♥"), faceDownCount = 1), TableauPile(cards("J♦"), 0)),
                waste = cards("10♠"),
            )

        assertFalse(KlondikeDeadEnd.isDeadEnd(position))
    }

    @Test
    fun `pulling a card back off a foundation to free a turn-over is not a dead end`() {
        // 5♠ comes down onto the 6♦, then the 4♥ onto it, turning the Q♣ over.
        val position =
            state(
                tableau = listOf(TableauPile(cards("Q♣ 4♥"), faceDownCount = 1), TableauPile(cards("6♦"), 0)),
                foundations = mapOf(Suit.SPADES to 5),
            )

        assertFalse(KlondikeDeadEnd.isDeadEnd(position))
    }

    @Test
    fun `a card that can go home is not a dead end`() {
        assertFalse(KlondikeDeadEnd.isDeadEnd(state(waste = listOf(card("A♦")))))
    }

    @Test
    fun `running out of budget never claims a dead end`() {
        val deadEnd = state(stock = cards("5♣ 7♦"), waste = cards("9♠"))

        assertFalse(KlondikeDeadEnd.isDeadEnd(deadEnd, nodeBudget = 1))
    }

    @Test
    fun `a won game is not a dead end`() {
        assertFalse(KlondikeDeadEnd.isDeadEnd(state(foundations = Suit.entries.associateWith { 13 })))
    }
}
