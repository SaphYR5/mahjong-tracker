package com.example.mahjongtracker.ui.tracksession

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mahjongtracker.data.hand.HandDao
import com.example.mahjongtracker.data.hand.ScoreTotals
import com.example.mahjongtracker.data.player.Player
import com.example.mahjongtracker.data.player.PlayerDao
import com.example.mahjongtracker.data.session.Session
import com.example.mahjongtracker.data.session.SessionDao
import com.example.mahjongtracker.data.session.Wind
import com.example.mahjongtracker.ui.navigation.sessionId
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
    val sessionName: String = "",
    val prevailingWind: Wind = Wind.EAST,
    val dealerSeat: Int = 0,
    val players: List<PlayerScore> = emptyList()
)

class TrackSessionViewModel(
    savedStateHandle: SavedStateHandle,
    private val sessionDao: SessionDao,
    playerDao: PlayerDao,
    private val handDao: HandDao,
    private val clock: () -> Long = System::currentTimeMillis
) : ViewModel() {

    private val sessionId = savedStateHandle.sessionId()

    val uiState: StateFlow<TrackSessionUiState> =
        combine(
            sessionDao.getSession(sessionId),
            playerDao.getPlayers(sessionId),
            handDao.getTotals(sessionId),
            ::toUiState
        ).stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = TrackSessionUiState()
        )

    init {
        viewModelScope.launch {
            sessionDao.updateLastAccessed(sessionId, clock())
        }
    }

    fun renameSession(name: String) {
        viewModelScope.launch {
            sessionDao.renameSession(sessionId, name.trim())
        }
    }

    fun updatePrevailingWind(wind: Wind) {
        viewModelScope.launch {
            sessionDao.updatePrevailingWind(sessionId, wind)
        }
    }

    fun updateDealer(seat: Int) {
        viewModelScope.launch {
            sessionDao.updateDealer(sessionId, seat)
        }
    }

    fun resetSession() {
        viewModelScope.launch {
            handDao.deleteAll(sessionId)
            sessionDao.updatePrevailingWind(sessionId, Wind.EAST)
            sessionDao.updateDealer(sessionId, 0)
        }
    }
}

// Pairs each player with their total score
fun toUiState(session: Session, players: List<Player>, totals: ScoreTotals): TrackSessionUiState {
    val scores = totals.asList()
    return TrackSessionUiState(
        sessionName = session.name,
        prevailingWind = session.prevailingWind,
        dealerSeat = session.dealerSeat,
        players = players
            .sortedBy { it.seat }
            .map { PlayerScore(seat = it.seat, name = it.name, score = scores[it.seat]) }
    )
}
