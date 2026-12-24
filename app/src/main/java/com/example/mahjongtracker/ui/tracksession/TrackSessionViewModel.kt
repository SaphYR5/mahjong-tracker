package com.example.mahjongtracker.ui.tracksession

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mahjongtracker.data.hand.HandDao
import com.example.mahjongtracker.data.hand.ScoreTotals
import com.example.mahjongtracker.data.player.Player
import com.example.mahjongtracker.data.player.PlayerDao
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PlayerScore(
    val seat: Int,
    val name: String,
    val score: Int
)

data class TrackSessionUiState(
    val players: List<PlayerScore> = emptyList()
)

class TrackSessionViewModel(
    playerDao: PlayerDao,
    private val handDao: HandDao
) : ViewModel() {

    val uiState: StateFlow<TrackSessionUiState> =
        combine(playerDao.getPlayers(), handDao.getTotals(), ::toUiState)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = TrackSessionUiState()
            )

    fun resetScores() {
        viewModelScope.launch {
            handDao.deleteAll()
        }
    }
}

// Pairs each player with their total score
fun toUiState(players: List<Player>, totals: ScoreTotals): TrackSessionUiState {
    val scores = totals.asList()
    return TrackSessionUiState(
        players = players
            .sortedBy { it.seat }
            .map { PlayerScore(seat = it.seat, name = it.name, score = scores[it.seat]) }
    )
}
