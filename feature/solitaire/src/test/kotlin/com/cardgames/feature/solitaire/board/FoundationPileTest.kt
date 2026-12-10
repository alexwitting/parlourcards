package com.cardgames.feature.solitaire.board

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class FoundationPileTest {
    private fun shown(
        count: Int,
        lowestMoving: Int?,
    ) = (0 until count).filter { foundationCardShown(it, count, lowestMoving) }

    @Test
    fun `at rest only the top two cards are drawn`() {
        assertEquals(listOf(11, 12), shown(count = 13, lowestMoving = null))
        assertEquals(listOf(0), shown(count = 1, lowestMoving = null))
    }

    @Test
    fun `while cards fly up, they and the card they land on are drawn`() {
        // Complete from 9s home: the 10 (index 9) through the king are on their way.
        assertEquals((8..12).toList(), shown(count = 13, lowestMoving = 9))
    }

    @Test
    fun `a single card arriving changes nothing`() {
        assertEquals(listOf(4, 5), shown(count = 6, lowestMoving = 5))
    }

    @Test
    fun `a card in flight draws above every card at rest, on any foundation`() {
        // A 7 on its way home passes over a king resting on another foundation.
        assertTrue(foundationCardZ(index = 6, Flight.FLYING) > foundationCardZ(index = 12, Flight.AT_REST))
        // Landing on the card before it, and in a pile, the higher rank is on top.
        assertTrue(foundationCardZ(index = 7, Flight.FLYING) > foundationCardZ(index = 6, Flight.FLYING))
        assertTrue(foundationCardZ(index = 12, Flight.AT_REST) > foundationCardZ(index = 11, Flight.AT_REST))
    }

    @Test
    fun `cards waiting to set off stay stacked as they were, under the ones already flying`() {
        // A column's 7 (6th card) lies over its 8 (5th), and the waste's 9 (2nd) over its 8 (1st).
        assertTrue(foundationCardZ(index = 6, Flight.WAITING, leftFrom = 5) > foundationCardZ(index = 7, Flight.WAITING, leftFrom = 4))
        assertTrue(foundationCardZ(index = 8, Flight.WAITING, leftFrom = 1) > foundationCardZ(index = 7, Flight.WAITING, leftFrom = 0))
        // Anything waiting is above the resting piles and under everything already flying.
        assertTrue(foundationCardZ(index = 0, Flight.WAITING, leftFrom = 0) > foundationCardZ(index = 12, Flight.AT_REST))
        assertTrue(foundationCardZ(index = 0, Flight.FLYING) > foundationCardZ(index = 12, Flight.WAITING, leftFrom = 23))
    }
}
