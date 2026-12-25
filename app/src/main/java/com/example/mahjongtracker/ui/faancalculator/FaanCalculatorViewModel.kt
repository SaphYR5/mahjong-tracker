package com.example.mahjongtracker.ui.faancalculator

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mahjongtracker.data.player.Player
import com.example.mahjongtracker.data.player.PlayerDao
import com.example.mahjongtracker.data.session.Session
import com.example.mahjongtracker.data.session.SessionDao
import com.example.mahjongtracker.ui.navigation.sessionId
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class FaanCalculatorViewModel(
    savedStateHandle: SavedStateHandle,
    sessionDao: SessionDao,
    playerDao: PlayerDao
) : ViewModel() {

    private val sessionId = savedStateHandle.sessionId()

    val session: StateFlow<Session?> = sessionDao.getSession(sessionId)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null
        )

    val players: StateFlow<List<Player>> = playerDao.getPlayers(sessionId)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    var form by mutableStateOf(FaanForm())
        private set

    fun updateForm(newForm: FaanForm) {
        form = newForm
    }
}
