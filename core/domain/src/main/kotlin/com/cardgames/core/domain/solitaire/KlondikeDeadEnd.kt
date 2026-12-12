package com.cardgames.core.domain.solitaire

import com.cardgames.core.domain.cards.Card
import com.cardgames.core.domain.cards.Suit

/**
 * Whether a Klondike position is a dead end: no sequence of moves from it ever gets a card onto a
 * foundation (beyond what's there now) or turns a face-down card over — the only two things that
 * move a game forward. Everything else (turning the stock, recycling the waste, playing waste cards
 * to the columns, shuffling runs between columns, pulling a card back off a foundation) only
 * rearranges what's already showing, so the search walks every position reachable that way and
 * stops the moment one of them can make progress. The columns are interchangeable — which column a
 * pile sits in never changes what can be played — so positions that differ only in the order of
 * their columns count as one; without that, a king shuttling between empty columns or a run moved
 * back and forth multiplies the search many times over (a real dead end took 28,800 positions
 * instead of 1,200).
 *
 * Unlike [KlondikeSolver] (which can only say "no win found within budget"), a `true` here is a
 * proof: every reachable position was looked at. When the search runs out of [nodeBudget] or
 * passes [deadlineNanos], or [stop] says to give up, the answer is `false` — never claim a dead end
 * that isn't one. Pure and synchronous, like [KlondikeEngine]; callers run it off the main thread.
 *
 * [prove] also hands back what it looked at, as a [Proof]: every position the search reached with as
 * many cards home is a dead end too (nothing from it reaches beyond what the search already saw), so
 * a caller can answer the next few moves of a dead game — drawing, recycling, shuffling runs about —
 * without searching again.
 */
object KlondikeDeadEnd {
    fun isDeadEnd(
        state: KlondikeState,
        nodeBudget: Int = DEFAULT_NODE_BUDGET,
        deadlineNanos: Long = Long.MAX_VALUE,
        stop: () -> Boolean = { false },
    ): Boolean = prove(state, nodeBudget, deadlineNanos, stop) != null

    /** The proof that [state] is a dead end, or null when it isn't (or the search gave up). */
    fun prove(
        state: KlondikeState,
        nodeBudget: Int = DEFAULT_NODE_BUDGET,
        deadlineNanos: Long = Long.MAX_VALUE,
        stop: () -> Boolean = { false },
    ): Proof? {
        if (KlondikeEngine.isWon(state)) return null
        val homeCards = state.homeCards
        val hiddenCards = state.hiddenCards
        val seen = HashSet<Position>()
        val stack = ArrayDeque<KlondikeState>()
        seen += Position(state)
        stack.addLast(state)
        var nodes = 0
        while (stack.isNotEmpty()) {
            if (nodes >= nodeBudget || System.nanoTime() >= deadlineNanos || stop()) return null
            nodes++
            val current = stack.removeLast()
            for (move in KlondikeEngine.legalMoves(current)) {
                val next = KlondikeEngine.apply(current, move)
                if (next.homeCards > homeCards || next.hiddenCards < hiddenCards) return null
                if (seen.add(Position(next))) stack.addLast(next)
            }
        }
        return Proof(seen.filterTo(HashSet()) { it.homeCards == homeCards })
    }

    /**
     * The positions a proof showed to be dead ends. Only those with as many cards home as the one
     * proven: one with a card pulled back off a foundation can still put it back, which a fresh
     * search would count as progress.
     */
    class Proof internal constructor(
        private val positions: Set<Position>,
    ) {
        operator fun contains(state: KlondikeState): Boolean = Position(state) in positions
    }

    /**
     * The cards' places only — not the move count or the waste fan's display batch — with the
     * columns as a set, so their order doesn't count (no two piles are alike: every card is in one).
     */
    internal data class Position(
        val piles: Set<TableauPile>,
        val foundations: Map<Suit, Int>,
        val stock: List<Card>,
        val waste: List<Card>,
    ) {
        constructor(state: KlondikeState) :
            this(state.tableau.filterNot { it.isEmpty }.toSet(), state.foundations, state.stock, state.waste)

        val homeCards: Int get() = foundations.values.sum()
    }

    private val KlondikeState.homeCards: Int get() = foundations.values.sum()
    private val KlondikeState.hiddenCards: Int get() = tableau.sumOf { it.faceDownCount }

    /** Generous: a dead end usually leaves a few thousand positions at most to look through. */
    const val DEFAULT_NODE_BUDGET = 50_000
}
