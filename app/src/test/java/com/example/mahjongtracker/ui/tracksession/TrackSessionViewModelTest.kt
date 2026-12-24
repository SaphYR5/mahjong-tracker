package com.example.mahjongtracker.ui.tracksession

import com.example.mahjongtracker.data.hand.ScoreTotals
import com.example.mahjongtracker.data.player.Player
import com.example.mahjongtracker.data.session.Session
import com.example.mahjongtracker.data.session.Wind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TrackSessionViewModelTest {
    private val session = Session(1, "Christmas", 0L, Wind.SOUTH, dealerSeat = 2)

    @Test
    fun toUiState_pairsEachPlayerWithTheirScore() {
        val players = listOf(Player(1, 0, "A"), Player(1, 1, "B"), Player(1, 2, "C"), Player(1, 3, "D"))
        val state = toUiState(session, players, ScoreTotals(16, -16, 384, -384))
        assertEquals("Christmas", state.sessionName)
        assertEquals(Wind.SOUTH, state.prevailingWind)
        assertEquals(2, state.dealerSeat)
        assertEquals(
            listOf(
                PlayerScore(0, "A", 16),
                PlayerScore(1, "B", -16),
                PlayerScore(2, "C", 384),
                PlayerScore(3, "D", -384)
            ),
            state.players
        )
    }

    @Test
    fun toUiState_sortsPlayersBySeat() {
        val players = listOf(Player(1, 2, "C"), Player(1, 0, "A"), Player(1, 3, "D"), Player(1, 1, "B"))
        val state = toUiState(session, players, ScoreTotals(1, 2, 3, 4))
        assertEquals(listOf(0, 1, 2, 3), state.players.map { it.seat })
        assertEquals(listOf(1, 2, 3, 4), state.players.map { it.score })
    }

    @Test
    fun toUiState_noPlayersYet_isEmpty() {
        val state = toUiState(session, emptyList(), ScoreTotals(0, 0, 0, 0))
        assertTrue(state.players.isEmpty())
    }
}
