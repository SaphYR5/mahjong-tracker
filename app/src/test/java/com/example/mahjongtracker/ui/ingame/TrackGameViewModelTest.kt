package com.example.mahjongtracker.ui.ingame

import com.example.mahjongtracker.data.Player
import com.example.mahjongtracker.data.ScoreTotals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TrackGameViewModelTest {

    @Test
    fun toUiState_pairsEachPlayerWithTheirScore() {
        val players = listOf(Player(0, "Amy"), Player(1, "Ben"), Player(2, "Cat"), Player(3, "Dan"))
        val state = toUiState(players, ScoreTotals(16, -16, 384, -384))
        assertEquals(
            listOf(
                PlayerScore(0, "Amy", 16),
                PlayerScore(1, "Ben", -16),
                PlayerScore(2, "Cat", 384),
                PlayerScore(3, "Dan", -384)
            ),
            state.players
        )
    }

    @Test
    fun toUiState_sortsPlayersBySeat() {
        val players = listOf(Player(2, "Cat"), Player(0, "Amy"), Player(3, "Dan"), Player(1, "Ben"))
        val state = toUiState(players, ScoreTotals(1, 2, 3, 4))
        assertEquals(listOf(0, 1, 2, 3), state.players.map { it.seat })
        assertEquals(listOf(1, 2, 3, 4), state.players.map { it.score })
    }

    @Test
    fun toUiState_noPlayersYet_isEmpty() {
        val state = toUiState(emptyList(), ScoreTotals(0, 0, 0, 0))
        assertTrue(state.players.isEmpty())
    }
}
