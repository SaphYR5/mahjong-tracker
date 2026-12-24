package com.example.mahjongtracker.ui.recordwin

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mahjongtracker.data.hand.HandDao
import com.example.mahjongtracker.data.player.Player
import com.example.mahjongtracker.data.player.PlayerDao
import com.example.mahjongtracker.ui.navigation.sessionId
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class RecordWinViewModel(
    savedStateHandle: SavedStateHandle,
    playerDao: PlayerDao,
    private val handDao: HandDao,
    private val clock: () -> Long = System::currentTimeMillis
) : ViewModel() {

    private val sessionId = savedStateHandle.sessionId()

    val players: StateFlow<List<Player>> = playerDao.getPlayers(sessionId)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    var form by mutableStateOf(RecordWinForm())
        private set

    fun updateForm(newForm: RecordWinForm) {
        form = newForm
    }

    suspend fun save() {
        handDao.insert(form.toHand(sessionId, clock()))
    }
}
