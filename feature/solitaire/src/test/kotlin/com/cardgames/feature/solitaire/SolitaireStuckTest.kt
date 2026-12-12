package com.cardgames.feature.solitaire

import com.cardgames.core.domain.cards.Card
import com.cardgames.core.domain.cards.Rank
import com.cardgames.core.domain.cards.Suit
import com.cardgames.core.domain.solitaire.KlondikeState
import com.cardgames.core.domain.solitaire.TableauPile
import com.cardgames.core.testing.FakeClockProvider
import com.cardgames.core.testing.FakeSavedGameRepository
import com.cardgames.core.testing.FakeSeedProvider
import com.cardgames.core.testing.FakeSettingsRepository
import com.cardgames.core.testing.FakeStatsRepository
import com.cardgames.core.testing.FakeWinnableDealCache
import com.cardgames.core.testing.MainDispatcherExtension
import kotlinx.coroutines.Dispatchers
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.RegisterExtension

/** "No moves left": shown the moment a game is a proven dead end, and only then. */
class SolitaireStuckTest {
    @JvmField
    @RegisterExtension
    val mainDispatcherExtension = MainDispatcherExtension()

    private fun viewModel() =
        SolitaireViewModel(
            FakeSeedProvider(seed = 42L),
            FakeClockProvider(),
            FakeSavedGameRepository(),
            FakeStatsRepository(),
            FakeSettingsRepository().apply { settings = settings.copy(drawCount = 1) },
            FakeWinnableDealCache(),
            Dispatchers.Unconfined,
        ).also { it.shuffleMillis = 0 }

    private val emptyPile = TableauPile(emptyList(), 0)

    private fun craftedState(
        stock: List<Card> = emptyList(),
        waste: List<Card> = emptyList(),
    ) = KlondikeState(
        seed = 0L,
        drawCount = 1,
        tableau = List(7) { emptyPile },
        foundations = Suit.entries.associateWith { 0 },
        stock = stock,
        waste = waste,
    )

    /** Sends [intent], then lands any motion it started (and any it leads to). */
    private fun SolitaireViewModel.play(intent: SolitaireIntent) {
        onIntent(intent)
        repeat(MAX_CHAINED_MOTIONS) { state.value.pending?.let { onIntent(SolitaireIntent.MoveLanded(it.id)) } }
    }

    @Test
    fun `no moves left shows the moment the position becomes a dead end, without going round the stock`() {
        val vm = viewModel()
        // The ace can go home; after that only the 9♣ is left in the stock, and it can never move.
        vm.overrideGameForTest(craftedState(stock = listOf(Card(Suit.CLUBS, Rank.NINE)), waste = listOf(Card(Suit.HEARTS, Rank.ACE))))
        assertFalse(vm.state.value.isStuck)

        vm.play(SolitaireIntent.TapWaste)
        assertTrue(vm.state.value.isStuck)

        vm.play(SolitaireIntent.Undo)
        assertFalse(vm.state.value.isStuck)
    }

    @Test
    fun `once stuck, the moves still open keep the message up, even while their cards are in flight`() {
        val vm = viewModel()
        vm.overrideGameForTest(craftedState(stock = listOf(Card(Suit.CLUBS, Rank.NINE), Card(Suit.DIAMONDS, Rank.SEVEN))))
        assertTrue(vm.state.value.isStuck)

        repeat(3) {
            vm.onIntent(SolitaireIntent.TapStock)
            val inFlight = vm.state.value
            assertNotNull(inFlight.pending)
            assertTrue(inFlight.isStuck)
            vm.onIntent(SolitaireIntent.MoveLanded(inFlight.pending!!.id))
            assertTrue(vm.state.value.isStuck)
        }
    }

    @Test
    fun `a playable card still in the stock is not a dead end`() {
        val vm = viewModel()
        val stock = listOf(Card(Suit.HEARTS, Rank.ACE), Card(Suit.CLUBS, Rank.NINE), Card(Suit.SPADES, Rank.SEVEN))

        vm.overrideGameForTest(craftedState(stock = stock))
        vm.play(SolitaireIntent.TapStock)

        assertFalse(vm.state.value.isStuck)
    }
}

private const val MAX_CHAINED_MOTIONS = 3
