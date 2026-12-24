package com.example.mahjongtracker.ui.recordwin

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mahjongtracker.data.hand.HandDao
import com.example.mahjongtracker.data.player.Player
import com.example.mahjongtracker.data.player.PlayerDao
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class RecordWinViewModel(
    playerDao: PlayerDao,
    private val handDao: HandDao,
    private val clock: () -> Long = System::currentTimeMillis
) : ViewModel() {

    val players: StateFlow<List<Player>> = playerDao.getPlayers()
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
        handDao.insert(form.toHand(clock()))
    }
}
