package com.example.mahjongtracker.ui.history

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mahjongtracker.data.hand.Hand
import com.example.mahjongtracker.data.hand.HandDao
import com.example.mahjongtracker.data.player.Player
import com.example.mahjongtracker.data.player.PlayerDao
import com.example.mahjongtracker.ui.common.formatPreview
import com.example.mahjongtracker.ui.navigation.sessionId
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HandItem(
    val handId: Int,
    val number: Int,
    val description: String,
    val changes: String
)

data class HistoryUiState(
    val hands: List<HandItem> = emptyList()
)

class HistoryViewModel(
    savedStateHandle: SavedStateHandle,
    playerDao: PlayerDao,
    private val handDao: HandDao
) : ViewModel() {

    private val sessionId = savedStateHandle.sessionId()

    val uiState: StateFlow<HistoryUiState> =
        combine(handDao.getHands(sessionId), playerDao.getPlayers(sessionId), ::toHistoryUiState)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = HistoryUiState()
            )

    fun deleteHand(handId: Int) {
        viewModelScope.launch {
            handDao.deleteHand(handId)
        }
    }
}

fun toHistoryUiState(hands: List<Hand>, players: List<Player>): HistoryUiState {
    val names = players.sortedBy { it.seat }.map { it.name }
    return HistoryUiState(
        hands = hands.mapIndexed { index, hand ->
            HandItem(
                handId = hand.handId,
                number = hands.size - index,
                description = describeHand(hand, names),
                changes = formatPreview(hand.changes(), names)
            )
        }
    )
}
