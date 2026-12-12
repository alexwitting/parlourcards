package com.cardgames.feature.stats

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cardgames.core.domain.game.GameId
import com.cardgames.core.ui.cards.GameArt
import com.cardgames.core.ui.chrome.ChromeShapes
import com.cardgames.core.ui.chrome.ListDetailPage
import com.cardgames.core.ui.chrome.PaneHeader
import com.cardgames.core.ui.chrome.SettingsDivider
import com.cardgames.core.ui.chrome.SettingsGroup
import com.cardgames.core.ui.chrome.SettingsRow
import com.cardgames.core.ui.icons.ParlourIcons
import com.cardgames.core.ui.layout.FormFactor
import com.cardgames.core.ui.text.displayName
import com.cardgames.core.ui.text.formatDuration
import com.cardgames.core.ui.theme.CardGamesTheme

/**
 * Stats: on a phone the list, or one [game]'s page when set; on a tablet both side by side, with
 * [game] (else Gin) open beside the list ([ListDetailPage]).
 */
@Composable
fun StatsScreen(
    onNavigateBack: () -> Unit,
    onOpenGame: (GameId) -> Unit,
    modifier: Modifier = Modifier,
    game: GameId? = null,
) {
    val viewModel: StatsViewModel = hiltViewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()
    StatsContent(state = state, onNavigateBack = onNavigateBack, onOpenGame = onOpenGame, modifier = modifier, game = game)
}

/** What the tablet's right pane shows: a game's stats, or every Gin match. */
internal sealed interface StatsPane {
    data class Game(
        val game: GameId,
    ) : StatsPane

    data object AllMatches : StatsPane
}

/**
 * Stats (A2, and a game's page A2b/A2c) with no ViewModel — what previews and tests render. On a
 * phone, this week's games as a chart and a headline per game, each opening that game's page; or,
 * when [game] is set, that page. On a tablet, the list with the chosen game's page beside it.
 */
@Composable
internal fun StatsContent(
    state: StatsState,
    onNavigateBack: () -> Unit,
    onOpenGame: (GameId) -> Unit,
    modifier: Modifier = Modifier,
    game: GameId? = null,
) {
    val tablet = CardGamesTheme.formFactor == FormFactor.TABLET
    var picked by rememberSaveable { mutableStateOf(game ?: GameId.GIN_RUMMY) }
    var allMatches by rememberSaveable { mutableStateOf(false) }
    val pane: StatsPane? =
        when {
            tablet && allMatches -> StatsPane.AllMatches
            tablet -> StatsPane.Game(picked)
            else -> game?.let(StatsPane::Game)
        }
    ListDetailPage(
        title = StatsCopy.STATS,
        onNavigateBack = onNavigateBack,
        detail = pane,
        detailHeader = { shown ->
            when (shown) {
                is StatsPane.Game -> PaneHeader(shown.game.displayName, overline = StatsCopy.STATS)
                StatsPane.AllMatches ->
                    PaneHeader(StatsCopy.ALL_MATCHES, overline = GameId.GIN_RUMMY.displayName, onBack = {
                        allMatches =
                            false
                    })
            }
        },
        listWidth = LIST_WIDTH,
        list = {
            StatsList(
                state,
                picked = picked.takeIf { tablet },
                onOpenGame =
                    if (tablet) {
                        { chosen ->
                            picked = chosen
                            allMatches = false
                        }
                    } else {
                        onOpenGame
                    },
            )
        },
        detailContent = { shown ->
            when (shown) {
                is StatsPane.Game -> GameStats(shown.game, state, onShowAllMatches = { allMatches = true })
                StatsPane.AllMatches -> MatchList(state.ginMatches)
            }
        },
        modifier = modifier,
    )
}

/** The week's chart, then a row per game ([picked] marked, tablet). */
@Composable
private fun StatsList(
    state: StatsState,
    picked: GameId?,
    onOpenGame: (GameId) -> Unit,
) {
    WeekCard(state.week, state.todayIndex)
    SettingsGroup(title = StatsCopy.Overview.BY_GAME) {
        GameRow(
            GameId.GIN_RUMMY,
            caption =
                if (state.gin.matches ==
                    0
                ) {
                    null
                } else {
                    "${StatsCopy.Overview.matches(state.gin.matches)} · ${StatsCopy.Overview.gins(state.gin.gins)}"
                },
            percent = state.gin.winPercent.takeIf { state.gin.matches > 0 },
            percentLabel = StatsCopy.Overview.MATCHES_WON,
            selected = picked == GameId.GIN_RUMMY,
        ) { onOpenGame(GameId.GIN_RUMMY) }
        SettingsDivider()
        val solitaire = state.solitaire
        GameRow(
            GameId.KLONDIKE,
            caption =
                if (solitaire.deals == 0) {
                    null
                } else {
                    StatsCopy.Overview.deals(solitaire.deals) +
                        (solitaire.bestSeconds?.let { StatsCopy.Overview.bestTime(formatDuration(it)) } ?: "")
                },
            percent = solitaire.solvedPercent.takeIf { solitaire.deals > 0 },
            percentLabel = StatsCopy.Overview.DEALS_SOLVED,
            selected = picked == GameId.KLONDIKE,
        ) { onOpenGame(GameId.KLONDIKE) }
    }
}

/** This week on a soft card: the total, and a bar per day, Monday first. */
@Composable
private fun WeekCard(
    week: List<Int>,
    todayIndex: Int,
) {
    val colors = CardGamesTheme.colors
    val most = week.maxOrNull()?.coerceAtLeast(1) ?: 1
    Column(
        modifier = Modifier.fillMaxWidth().background(colors.surfaceOnTable, ChromeShapes.Soft).padding(CardGamesTheme.spacing.lg),
        verticalArrangement = Arrangement.spacedBy(CardGamesTheme.spacing.md),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(StatsCopy.Overview.THIS_WEEK, color = colors.onTable, style = CardGamesTheme.type.overline, modifier = Modifier.weight(1f))
            Text(StatsCopy.Overview.ALL_GAMES, color = colors.onTableMuted, style = CardGamesTheme.type.rowCaption)
        }
        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(CardGamesTheme.spacing.lg)) {
            Column {
                Text("${week.sum()}", color = colors.onTable, style = CardGamesTheme.type.resultTitle)
                Text(
                    StatsCopy.Overview.gamesPlayed(week.sum()),
                    color = colors.onTableMuted,
                    style = CardGamesTheme.type.bodySmall,
                )
            }
            Row(
                modifier = Modifier.weight(1f).height(CHART_HEIGHT),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                week.forEachIndexed { index, count ->
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Box(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .height(BAR_MAX * count / most + BAR_MIN)
                                    .background(
                                        if (index ==
                                            todayIndex
                                        ) {
                                            colors.accent
                                        } else {
                                            colors.onTable.copy(alpha = BAR_ALPHA)
                                        },
                                        ChromeShapes.SegmentOption,
                                    ),
                        )
                        Text(DAY_INITIALS[index], color = colors.onTableMuted, style = CardGamesTheme.type.label)
                    }
                }
            }
        }
    }
}

/** A game's headline row: its cards, what's been played, and the win rate — or "—" before the first game. */
@Composable
private fun GameRow(
    game: GameId,
    caption: String?,
    percent: Int?,
    percentLabel: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = CardGamesTheme.colors
    val (ink, muted) = if (selected) colors.onPanel to colors.onPanelMuted else colors.onTable to colors.onTableMuted
    SettingsRow(
        label = game.displayName,
        caption = caption ?: StatsCopy.Overview.NO_GAMES_YET,
        selected = selected,
        modifier = Modifier.clickable(role = Role.Button, onClick = onClick),
        leading = { GameArt(game, cardWidth = ROW_ART_CARD) },
    ) {
        Column(horizontalAlignment = Alignment.End) {
            Text(percent?.let(StatsCopy.Game::percent) ?: StatsCopy.NONE, color = ink, style = CardGamesTheme.type.tally)
            Text(percentLabel, color = muted, style = CardGamesTheme.type.label)
        }
        Icon(ParlourIcons.ChevronRight, contentDescription = null, tint = muted, modifier = Modifier.size(16.dp))
    }
}

private val DAY_INITIALS = StatsCopy.Overview.DAY_INITIALS
private val CHART_HEIGHT = 64.dp
private val BAR_MAX = 38.dp
private val BAR_MIN = 4.dp
private const val BAR_ALPHA = 0.3f
private val ROW_ART_CARD = 28.dp

/** The tablet's stats list, beside the chosen game's page. */
private val LIST_WIDTH = 310.dp
